$execute store result score #variant_fits hc4.sys run hc5core_fits $(scale)
execute unless score #variant_fits hc4.sys matches 1 run return 0
execute store result score #old_max hc4.sys run attribute @s minecraft:generic.max_health get 1000
execute store result score #old_hp hc4.sys run data get entity @s Health 1000
$function hc4:profile/apply with storage hc4:variant_profiles values.$(variant)
# Keep full-health mobs full. A new day must never heal an injured mob.
execute store result score #new_max hc4.sys run attribute @s minecraft:generic.max_health get 1000
execute if score #old_hp hc4.sys >= #old_max hc4.sys store result entity @s Health float 0.001 run scoreboard players get #new_max hc4.sys
execute if score #old_hp hc4.sys > #new_max hc4.sys store result entity @s Health float 0.001 run scoreboard players get #new_max hc4.sys
