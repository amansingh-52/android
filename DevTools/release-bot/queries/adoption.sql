-- This query will process 47.2 GB when run.
-- Gather user count based on app version
select count(distinct user_pseudo_id) as users
FROM `zomato.com:plenary-beach-838.analytics_153126745.events_*`
WHERE _TABLE_SUFFIX BETWEEN '20201128' and '20201203'
and
platform = 'ANDROID'
and
app_info.version = '15.3.4'