import http from 'k6/http';

export const options = {
  scenarios: {
    rps_200: {
      executor: 'constant-arrival-rate',
      rate: 200,          // 200 zahteva u sekundi
      timeUnit: '1s',
      duration: '60s',    // traje 60 sekundi
      preAllocatedVUs: 200,
      maxVUs: 600,
    },
  },
};

export default function () {
  http.get('http://localhost:8082/api/posts?page=0&size=50');
}