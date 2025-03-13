with recursive tree_content as (
	select cc.id, cc.composition_type, 
		concat(c.node_id, '/', CONCAT_WS(':',cc.node_id, cc.member_index)) as node_id, 
		cc.parent_id, cc.time 
	from ehr.composition c inner join ehr.composition_contents cc on cc.composition_id = c.id 
	where c.id = 1 and cc.parent_id is null

	union all

	select cc.id, cc.composition_type, concat(tc.node_id,'/', CONCAT_WS(':',cc.node_id, cc.member_index)) as node_id, cc.parent_id, cc.time 
	from ehr.composition_contents cc inner join tree_content tc on cc.parent_id = tc.id
)
select * from (
	--magnitude,unit,numerator,denominator,code,terminology
	select 
			case 
        		when ob_fields.key like '%_value' then node_path
        		else concat(node_path,'|',ob_fields.key )
    		end as column_name,
			ob_fields.value 
		from (
			select tc.node_id as node_path,
				co.magnitude, co.unit, co.numerator, co.denominator, co.boolean_value,co.string_value, co.code, co.terminology 
			from tree_content tc join ehr.composition_observation co on co.content_id = tc.id
			where tc.composition_type = 'ELEMENT'
	) as observations,
	jsonb_each_text(to_jsonb(observations) - 'node_path') as ob_fields
	WHERE ob_fields.value IS NOT NULL
	
	
	union
	
	select node_path || '/' || ob_with_fields.key AS column_name, ob_with_fields.value from (
			select tc.id as group_id, tc.node_id as node_path, tc.time
			from tree_content tc 
			where tc.composition_type = 'EVENT'
	) as observations,
	jsonb_each_text(to_jsonb(observations) - 'group_id' - 'node_path') as ob_with_fields
	WHERE ob_with_fields.value IS NOT NULL
	
	union
	
	select node_id || '/' || 
		case 
        	when key like 'context_%' then regexp_replace(key, '_', '/', '')
        	else regexp_replace(key, '_', '|', '')
    	end as column_name, value from (
			select * from ehr.composition where id = 1
	) as composition_data,
	jsonb_each_text(to_jsonb(composition_data) - 'id' - 'ehr_id' - 'template_id' -'node_id' - 'created_on')
	WHERE value IS NOT NULL
	
	order by column_name
	
	
)
--where column_name like '%examination_of_cranial_nerves/examination_of_the_tongue/clinical_interpretation%'
;