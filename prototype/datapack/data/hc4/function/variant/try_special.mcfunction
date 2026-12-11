$execute store result score #variant_fits hc4.sys run hc5core_fits $(scale)
execute unless score #variant_fits hc4.sys matches 1 run return 0
execute if entity @s[tag=hc4_normal] run function hc4:scan/reclassify_normal
$function hc4:variant/$(variant)
