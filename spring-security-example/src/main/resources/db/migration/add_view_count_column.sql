-- Migration script to add view_count column to posts table
-- This script can be used if you need to add the view_count column to an existing database
-- when switching from create-drop to update mode

-- Add view_count column with default value of 0
ALTER TABLE posts
ADD COLUMN IF NOT EXISTS view_count BIGINT NOT NULL DEFAULT 0;

-- Update any existing posts to have 0 views
UPDATE posts
SET view_count = 0
WHERE view_count IS NULL;

-- Optional: Add an index on view_count if you plan to query/sort by views frequently
CREATE INDEX IF NOT EXISTS idx_posts_view_count ON posts(view_count DESC);

-- Optional: Add a comment to document the column
COMMENT ON COLUMN posts.view_count IS 'Number of times this post/video has been viewed';

