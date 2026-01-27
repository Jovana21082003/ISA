#!/usr/bin/env python3
"""
Load Distribution Test Script (Python version)
Distributes view-increment requests across multiple replicas using round-robin strategy
"""

import argparse
import requests
import time
import concurrent.futures
from typing import List, Dict, Tuple
from collections import defaultdict

# ANSI color codes
class Colors:
    CYAN = '\033[96m'
    GREEN = '\033[92m'
    YELLOW = '\033[93m'
    RED = '\033[91m'
    WHITE = '\033[97m'
    RESET = '\033[0m'

def print_header(text: str, color: str = Colors.CYAN):
    print(f"\n{color}{'=' * 40}")
    print(text)
    print(f"{'=' * 40}{Colors.RESET}\n")

def check_replica_availability(replicas: List[str]) -> List[str]:
    """Check which replicas are online"""
    print(f"{Colors.YELLOW}Checking replica availability...{Colors.RESET}")
    available = []

    for replica_url in replicas:
        try:
            response = requests.get(f"{replica_url}/api/replicas/info", timeout=5)
            if response.status_code == 200:
                info = response.json()
                print(f"  {Colors.GREEN}✓ {info['replicaId']} is online at {replica_url}{Colors.RESET}")
                available.append(replica_url)
        except Exception as e:
            print(f"  {Colors.RED}✗ Replica at {replica_url} is offline{Colors.RESET}")

    return available

def increment_view(url: str, post_id: int) -> Dict:
    """Increment view count on a specific replica"""
    try:
        response = requests.post(f"{url}/api/replicas/videos/{post_id}/view", timeout=10)
        if response.status_code == 200:
            result = response.json()
            return {
                'success': True,
                'replica_url': url,
                'replica_id': result.get('replicaId'),
                'local_view_count': result.get('localViewCount')
            }
    except Exception as e:
        pass

    return {
        'success': False,
        'replica_url': url,
        'error': str(e)
    }

def distribute_requests(replicas: List[str], post_id: int, total_requests: int, concurrent_threads: int) -> Tuple[int, int, Dict[str, int], float]:
    """Distribute requests across replicas using round-robin"""
    print(f"{Colors.YELLOW}Distributing {total_requests} requests across replicas...{Colors.RESET}\n")

    success_count = 0
    failure_count = 0
    replica_stats = defaultdict(int)

    start_time = time.time()

    with concurrent.futures.ThreadPoolExecutor(max_workers=concurrent_threads) as executor:
        futures = []

        # Submit requests in round-robin fashion
        for i in range(total_requests):
            replica_url = replicas[i % len(replicas)]
            future = executor.submit(increment_view, replica_url, post_id)
            futures.append(future)

            # Show progress
            if (i + 1) % 5 == 0:
                print(f"  {Colors.CYAN}Sent {i + 1}/{total_requests} requests...{Colors.RESET}")

        # Collect results
        print(f"\n{Colors.YELLOW}Waiting for all requests to complete...{Colors.RESET}\n")

        for future in concurrent.futures.as_completed(futures):
            result = future.result()
            if result['success']:
                success_count += 1
                replica_stats[result['replica_url']] += 1
            else:
                failure_count += 1
                print(f"  {Colors.RED}✗ Request failed: {result.get('error', 'Unknown error')}{Colors.RESET}")

    duration = time.time() - start_time

    return success_count, failure_count, replica_stats, duration

def get_final_counts(replicas: List[str], post_id: int) -> Dict[str, int]:
    """Query final view counts from each replica"""
    print(f"{Colors.YELLOW}Final local view counts on each replica:{Colors.RESET}")
    counts = {}

    for replica_url in replicas:
        try:
            response = requests.get(f"{replica_url}/api/replicas/videos/{post_id}/view", timeout=5)
            if response.status_code == 200:
                data = response.json()
                replica_id = data.get('replicaId', 'unknown')
                view_count = data.get('localViewCount', 0)
                counts[replica_id] = view_count
                print(f"  {Colors.CYAN}{replica_id}: {view_count} views{Colors.RESET}")
        except Exception:
            print(f"  {Colors.RED}{replica_url}: Failed to get view count{Colors.RESET}")

    return counts

def main():
    parser = argparse.ArgumentParser(description='Load Distribution Test for Multi-Replica System')
    parser.add_argument('--post-id', type=int, default=1, help='Post ID to test (default: 1)')
    parser.add_argument('--requests', type=int, default=30, help='Total number of requests (default: 30)')
    parser.add_argument('--threads', type=int, default=10, help='Concurrent threads (default: 10)')

    args = parser.parse_args()

    print_header("Load Distribution Test")

    print(f"{Colors.YELLOW}Configuration:{Colors.RESET}")
    print(f"  {Colors.WHITE}Post ID: {args.post_id}{Colors.RESET}")
    print(f"  {Colors.WHITE}Total Requests: {args.requests}{Colors.RESET}")
    print(f"  {Colors.WHITE}Concurrent Threads: {args.threads}{Colors.RESET}\n")

    # Define replica URLs
    replicas = [
        "http://localhost:8091",
        "http://localhost:8092",
        "http://localhost:8093"
    ]

    # Check availability
    available_replicas = check_replica_availability(replicas)

    if not available_replicas:
        print(f"\n{Colors.RED}ERROR: No replicas are online!{Colors.RESET}")
        print(f"{Colors.YELLOW}Please start replicas first{Colors.RESET}")
        return 1

    print(f"\n{Colors.GREEN}Found {len(available_replicas)} online replica(s){Colors.RESET}\n")

    # Distribute requests
    success, failure, stats, duration = distribute_requests(
        available_replicas,
        args.post_id,
        args.requests,
        args.threads
    )

    # Display results
    print_header("Test Results")

    print(f"{Colors.WHITE}Total Requests: {args.requests}{Colors.RESET}")
    print(f"{Colors.GREEN}Successful: {success}{Colors.RESET}")
    print(f"{Colors.RED}Failed: {failure}{Colors.RESET}")
    print(f"{Colors.WHITE}Duration: {duration:.2f} seconds{Colors.RESET}")
    print(f"{Colors.WHITE}Requests per second: {args.requests / duration:.2f}{Colors.RESET}\n")

    print(f"{Colors.YELLOW}Distribution across replicas:{Colors.RESET}")
    for replica_url in available_replicas:
        count = stats[replica_url]
        percentage = (count / args.requests) * 100
        print(f"  {Colors.WHITE}{replica_url}: {count} requests ({percentage:.1f}%){Colors.RESET}")

    print()

    # Get final counts
    get_final_counts(available_replicas, args.post_id)

    print_header("Test completed!", Colors.GREEN)

    return 0

if __name__ == '__main__':
    exit(main())

