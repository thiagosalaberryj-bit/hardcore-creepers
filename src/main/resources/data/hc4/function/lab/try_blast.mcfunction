$execute store result score #variant_fits hc4.sys run hc5core_fits spawn $(scale)
execute unless score #variant_fits hc4.sys matches 1 run return run tellraw @s {"translate":"hc5core.lab.space","color":"red"}
function hc4:lab/measure_start
$execute summon minecraft:creeper run function hc4:lab/blast_init/$(variant)
