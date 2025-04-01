with recursive tree_content as (
select id, composition_id, composition_type, archetype_id, CONCAT_WS(':',node_id, member_index) as node_id, parent_id from ehr.composition_contents where composition_id = 1 and parent_id is null

union all

select cc.id, cc.composition_id, cc.composition_type, concat(tc.archetype_id,'/', cc.archetype_id), concat(tc.node_id,'/', CONCAT_WS(':',cc.node_id, cc.member_index)), cc.parent_id from ehr.composition_contents cc inner join tree_content tc on cc.parent_id = tc.id
)
select tc.id as group_id, tc.composition_id, co.archetype_id as archetype_id, tc.node_id as node_path, co.event_time, co.magnitude, co.unit, co.boolean_value,co.string_value, co.coded_terminology, co.coded_value  from tree_content tc join ehr.composition_observation co on co.content_id = tc.id
order by group_id
;