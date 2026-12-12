execute unless score #lab hc4.sys matches 1 run return 0
execute at @s positioned ~6 ~ ~-3 if entity @e[dx=0,dy=3,dz=6] run return run tellraw @s {"text":"Hay entidades en la zona del muro.","color":"red"}
execute at @s run fill ~6 ~ ~-3 ~6 ~3 ~3 minecraft:stone keep
tellraw @s {"text":"[Abrir pruebas de IA desde este punto]","color":"green","underlined":true,"clickEvent":{"action":"run_command","value":"/hc5_ia"}}
