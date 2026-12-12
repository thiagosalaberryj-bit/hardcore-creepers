execute unless score #lab hc4.sys matches 1 run return 0
execute at @s positioned ~11 ~ ~2 if entity @e[dx=2,dy=1,dz=0] run return run tellraw @s {"text":"Hay entidades en la zona de las hojas.","color":"red"}
execute at @s run fill ~11 ~ ~2 ~13 ~1 ~2 minecraft:oak_leaves[persistent=true] keep
tellraw @s {"text":"[Abrir pruebas de IA]","color":"green","underlined":true,"clickEvent":{"action":"run_command","value":"/hc5_ia"}}
