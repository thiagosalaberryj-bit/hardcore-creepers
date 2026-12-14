execute unless entity @s[gamemode=survival] run tellraw @s {"translate":"hc5core.lab.survivalFirst","color":"red"}
execute if entity @s[gamemode=survival] at @s run function hc4:lab/blast_start/singularidad
