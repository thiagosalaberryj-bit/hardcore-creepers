execute if score #lab hc4.sys matches 1 run gamerule mobGriefing false
execute unless score #lab hc4.sys matches 1 run tellraw @s {"translate":"hc5core.lab.required","color":"red"}
