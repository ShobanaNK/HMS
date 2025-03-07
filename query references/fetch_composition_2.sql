select * from (select node_path || '|' || key AS column_name, value from (
	with recursive tree_content as (
		select cc.id, concat(c.node_id, '/', CONCAT_WS(':',cc.node_id, cc.member_index)) as node_id, cc.parent_id from ehr.composition c inner join ehr.composition_contents cc on cc.composition_id = c.id where c.id = 2 and cc.parent_id is null

		union all

		select cc.id, concat(tc.node_id,'/', CONCAT_WS(':',cc.node_id, cc.member_index)) as node_id, cc.parent_id from ehr.composition_contents cc inner join tree_content tc on cc.parent_id = tc.id
		)
		select tc.id as group_id, co.id as ob_id, tc.node_id as node_path, co.magnitude, co.unit, co.numerator, co.denominator, co.boolean_value,co.string_value, co.coded_terminology, co.coded_value , co.event_time from tree_content tc join ehr.composition_observation co on co.content_id = tc.id
) as observations,
jsonb_each_text(to_jsonb(observations) - 'group_id' - 'node_path' - 'event_time' - 'ob_id')
WHERE value IS NOT NULL
order by ob_id)
--where column_name like '%examination_of_cranial_nerves/examination_of_the_tongue/clinical_interpretation%'
;