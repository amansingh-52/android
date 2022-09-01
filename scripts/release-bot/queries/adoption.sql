-- This query will process 20.12 GB when run.
-- Gather user count based on app version
select count(distinct user_pseudo_id) as users
FROM `grofers-consumer-app.analytics_152023780.events_*`
WHERE _TABLE_SUFFIX BETWEEN '20220710' and '20220720'
and
platform = 'ANDROID'
and
app_info.version = '14.2.25'