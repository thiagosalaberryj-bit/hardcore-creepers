execute unless score #lab hc4.sys matches 1 run return 0
execute at @s unless block ~4 ~ ~-2 minecraft:stone run return run tellraw @s {"translate":"hc5core.lab.origin","color":"red"}
execute at @s unless block ~4 ~ ~2 minecraft:stone run return run tellraw @s {"translate":"hc5core.lab.origin","color":"red"}
execute at @s positioned ~4 ~ ~-1 if entity @e[dx=0,dy=5,dz=2] run return run tellraw @s {"translate":"hc5core.lab.occupied","color":"red"}
execute at @s run fill ~4 ~ ~-1 ~4 ~5 ~1 minecraft:stone keep
