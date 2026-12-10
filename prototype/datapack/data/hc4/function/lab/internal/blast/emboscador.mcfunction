execute unless entity @s[gamemode=survival] run tellraw @s {"text":"Pasa a supervivencia antes de la prueba de dano.","color":"red"}
execute if entity @s[gamemode=survival] at @s run function hc4:lab/blast_start/emboscador
