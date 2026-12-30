particle minecraft:soul_fire_flame ~ ~0.5 ~ 0.2 0.4 0.2 0.01 3 normal @a[distance=..48]
execute if score @s hc4.phase matches 0 run effect give @s minecraft:invisibility 5 0 true
execute if score @s hc4.phase matches 100 unless entity @s[tag=hc5_depths] run effect clear @s minecraft:invisibility
execute if score @s hc4.phase matches 100 if entity @s[tag=hc5_depths] run effect give @s minecraft:invisibility 3 0 true
execute if score @s hc4.phase matches 150 if entity @s[tag=hc5_depths] run effect clear @s minecraft:invisibility
scoreboard players add @s hc4.phase 5
execute if score @s hc4.phase matches 160.. unless entity @s[tag=hc5_depths] run scoreboard players set @s hc4.phase 0
execute if score @s hc4.phase matches 210.. run scoreboard players set @s hc4.phase 0
execute unless entity @s[tag=hc4_blast] if score @s hc4.cd matches ..0 run function hc4:skill/fantasma with storage hc4:variant_profiles abilities.fantasma

execute if score @s hc4.warn matches ..0 if entity @a[distance=..24,gamemode=survival] run function hc4:v5/fantasma_sound
