with recursive tree_content as (
select id, composition_id, composition_type, archetype_id, parent_id from ehr.composition_contents where composition_id = 2 and parent_id is null

union all

select cc.id, cc.composition_id, cc.composition_type, concat(tc.archetype_id,'/', cc.archetype_id), cc.parent_id from ehr.composition_contents cc inner join tree_content tc on cc.parent_id = tc.id
)

select tc.id as group_id, tc.composition_id, concat(tc.archetype_id,'/',mve.archetype_id) as archetype_id, mve.node_name, time, mve.magnitude, mve.unit, null as boolean_value, null as string_value, null as coded_terminology, null as coded_value  from tree_content tc join ehr.measured_value_elements mve on mve.content_id = tc.id
union
select tc.id as group_id, tc.composition_id, concat(tc.archetype_id,'/',mve.archetype_id) as archetype_id, mve.node_name, time, null as magnitude, null as unit, mve.boolean_value, null as string_value, null as coded_terminology, null as coded_value  from tree_content tc join ehr.boolean_value_elements mve on mve.content_id = tc.id
union
select tc.id as group_id, tc.composition_id, concat(tc.archetype_id,'/',mve.archetype_id) as archetype_id, mve.node_name, time, null as magnitude, null as unit, null as boolean_value, mve.string_value, null as coded_terminology, null as coded_value  from tree_content tc join ehr.string_value_elements mve on mve.content_id = tc.id
union
select tc.id as group_id, tc.composition_id, concat(tc.archetype_id,'/',mve.archetype_id) as archetype_id, mve.node_name, time, null as magnitude, null as unit, null as boolean_value, null as string_value, mve.coded_terminology, mve.coded_value  from tree_content tc join ehr.coded_value_elements mve on mve.content_id = tc.id
order by group_id
;