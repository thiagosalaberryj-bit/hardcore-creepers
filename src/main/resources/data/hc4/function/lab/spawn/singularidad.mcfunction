execute if score #lab hc4.sys matches 1 run function hc4:lab/internal/spawn/singularidad
execute unless score #lab hc4.sys matches 1 run tellraw @s {"translate":"hc5core.lab.prepare","color":"red"}
