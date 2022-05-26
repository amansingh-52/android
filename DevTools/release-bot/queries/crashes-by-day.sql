-- This query will process 1.3 GB when run.
-- Check the number of crashes per day for the past 7 days
SELECT
  COUNT(DISTINCT event_id) AS number_of_crashes,
  FORMAT_TIMESTAMP("%F", event_timestamp) AS date_of_crashes
FROM
 `zomato.com:plenary-beach-838.firebase_crashlytics.com_application_zomato_ANDROID`
WHERE
  event_timestamp >= TIMESTAMP_SUB(CURRENT_TIMESTAMP(),INTERVAL 168 HOUR)
AND event_timestamp < CURRENT_TIMESTAMP()
  GROUP BY
  date_of_crashes
ORDER BY
  date_of_crashes DESC