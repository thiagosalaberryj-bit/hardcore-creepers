tag @s add hc4_managed
tag @s add hc4_special
tag @s add hc4_flashbang
team join hc4_flashbang @s
function hc4:gear/clear
data merge entity @s {CustomName:'{"translate":"hc5core.variant.flashbang","color":"white","bold":true}',CustomNameVisible:1b,powered:0b,Glowing:0b,IMFlags:{ModifiedAttributes:1b,Attributes:{MAGIC_RESISTANCE:0d,PROJECTILE_DAMAGE_MULTIPLIER:1d}}}
function hc4:profile/apply with storage hc4:variant_profiles values.flashbang
execute store result entity @s Health float 0.001 run attribute @s minecraft:generic.max_health get 1000
tag @s add hc5_ready
