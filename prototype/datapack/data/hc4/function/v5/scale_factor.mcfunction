scoreboard players set #factor hc4.sys 1000
execute if score #damage_scale hc4.sys matches 1 if score #d hc4.sys matches 25..39 run function hc4:v5/scale/0
execute if score #damage_scale hc4.sys matches 1 if score #d hc4.sys matches 40..99 run function hc4:v5/scale/1
execute if score #damage_scale hc4.sys matches 1 if score #d hc4.sys matches 100..174 run function hc4:v5/scale/2
execute if score #damage_scale hc4.sys matches 1 if score #d hc4.sys matches 175..250 run function hc4:v5/scale/3
