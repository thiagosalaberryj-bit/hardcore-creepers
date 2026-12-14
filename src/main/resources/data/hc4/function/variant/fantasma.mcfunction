tag @s add hc4_managed
tag @s add hc4_special
tag @s add hc4_fullskill
tag @s add hc4_fantasma
team join hc4_fantasma @s
function hc4:gear/clear
data merge entity @s {CustomName:'{"translate":"hc5core.variant.fantasma","color":"aqua","bold":true}',CustomNameVisible:1b,powered:0b,Glowing:0b,IMFlags:{ModifiedAttributes:1b,Attributes:{MAGIC_RESISTANCE:0d,PROJECTILE_DAMAGE_MULTIPLIER:1d}}}
scoreboard players set @s hc4.cd 0
scoreboard players set @s hc4.warn 0
scoreboard players set @s hc4.burst 0
scoreboard players set @s hc4.phase 0
effect give @s minecraft:luck infinite 117 true

function hc4:profile/apply with storage hc4:variant_profiles values.fantasma
execute store result entity @s Health float 0.001 run attribute @s minecraft:generic.max_health get 1000

tag @s add hc5_ready
