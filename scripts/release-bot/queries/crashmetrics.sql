-- This query will process 40 KiB when run.
-- gather crash free users based on a date, app version
with c as ( SELECT 
event_date dt
, user_pseudo_id
, Count(*) crashes 
FROM `grofers-consumer-app.analytics_152023780.events_*`
WHERE 
_TABLE_SUFFIX BETWEEN 
'20210101' --@DS_START_DATE 
and
'20210102' --@DS_END_DATE
and
event_name = 'app_exception'
and
platform = 'ANDROID'
and
app_info.version = '2.1.1'
GROUP BY 1,2
)
select 
e.event_date dt
,e.platform
,count(distinct e.user_pseudo_id)                                                       as users
,count(distinct (if(c.user_pseudo_id is not null, c.user_pseudo_id, null)))             as crashedUsers
,count(distinct (if(c.user_pseudo_id is     null, e.user_pseudo_id, null)))             as crashFreeUsers
,sum(c.crashes)                                                                         as crashes
FROM `grofers-consumer-app.analytics_152023780.events_*` e
left join c on c.user_pseudo_id = e.user_pseudo_id and c.dt=e.event_date
WHERE 
_TABLE_SUFFIX BETWEEN 
'20210101' --@DS_START_DATE 
and
'20210102' --@DS_END_DATE
and
e.platform = 'ANDROID'
and
e.app_info.version = '2.1.1'
GROUP BY 1,2
ORDER BY 1 