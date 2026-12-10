tag @s add hc4_managed
tag @s add hc4_normal
function hc4:gear/clear
data merge entity @s {powered:0b}
execute store result storage hc4:normal health double 0.0008 run scoreboard players get #d hc4.sys
execute store result storage hc4:normal speed double 0.0016 run scoreboard players get #d hc4.sys
function hc4:variant/normal_attributes with storage hc4:normal
function hc4:profile/apply with storage hc4:variant_profiles values.normal
execute store result entity @s Health float 0.001 run attribute @s minecraft:generic.max_health get 1000

tag @s add hc5_irreversible

tag @s add hc5_ready
