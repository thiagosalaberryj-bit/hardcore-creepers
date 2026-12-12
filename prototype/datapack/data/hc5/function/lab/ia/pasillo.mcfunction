execute unless score #lab hc4.sys matches 1 run return 0
execute at @s positioned ~4 ~ ~-2 if entity @e[dx=14,dy=5,dz=4] run return run tellraw @s {"text":"Hay entidades en la zona del pasillo.","color":"red"}
execute at @s run fill ~4 ~ ~-2 ~18 ~5 ~-2 minecraft:stone keep
execute at @s run fill ~4 ~ ~2 ~18 ~5 ~2 minecraft:stone keep
execute at @s run fill ~18 ~ ~-1 ~18 ~5 ~1 minecraft:stone keep
tellraw @s {"text":"[Abrir pruebas de IA desde este punto]","color":"green","underlined":true,"clickEvent":{"action":"run_command","value":"/hc5_ia"}}
