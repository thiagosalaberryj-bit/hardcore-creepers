execute at @s positioned ~12 ~ ~ run function hc4:lab/try_spawn with storage hc4:variant_profiles values.kamikaze
execute if score #variant_fits hc4.sys matches 1 run tellraw @s {"text":"Kamikaze invocado a 12 bloques (+X).","color":"green"}
