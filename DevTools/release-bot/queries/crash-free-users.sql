-- This query will process 11.8 GB when run.
-- gather crash free users based on a date, app version
with c as (
SELECT 
  event_date dt
, user_pseudo_id
, Count(*) crashes 
FROM `zomato.com:plenary-beach-838.analytics_153126745.events_*` 
WHERE 
_TABLE_SUFFIX = '20201116'
and
event_name = 'app_exception'
and
platform = 'ANDROID'
and
app_info.version = '15.3.1'
GROUP BY 1,2
)

select 
  e.event_date dt
  ,e.platform
  ,count(distinct e.user_pseudo_id)                                                       as users
  ,count(distinct (if(c.user_pseudo_id is not null, c.user_pseudo_id, null)))             as crashedUsers
  ,count(distinct (if(c.user_pseudo_id is     null, e.user_pseudo_id, null)))             as crashFreeUsers
  ,sum(c.crashes)                                                                         as crashes
FROM `zomato.com:plenary-beach-838.analytics_153126745.events_*` e
left join c on c.user_pseudo_id = e.user_pseudo_id and c.dt=e.event_date
WHERE 
  _TABLE_SUFFIX = '20201116'
and
e.platform = 'ANDROID'
and
e.app_info.version = '15.3.1'
GROUP BY 1,2
ORDER BY 1