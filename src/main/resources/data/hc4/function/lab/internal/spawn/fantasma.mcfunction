execute at @s positioned ~12 ~ ~ run function hc4:lab/try_spawn with storage hc4:variant_profiles values.fantasma
execute if score #variant_fits hc4.sys matches 1 run tellraw @s {"translate":"hc5core.lab.spawn.fantasma","color":"green"}
