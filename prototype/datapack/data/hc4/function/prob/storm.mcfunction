scoreboard players operation #bonus hc4.sys = #full hc4.sys
scoreboard players operation #bonus hc4.sys -= #b7 hc4.sys
scoreboard players operation #den hc4.sys = #b7 hc4.sys
scoreboard players operation #den hc4.sys -= #b0 hc4.sys
scoreboard players operation #num hc4.sys = #den hc4.sys
scoreboard players operation #num hc4.sys -= #bonus hc4.sys
execute if score #bonus hc4.sys matches 1.. if score #den hc4.sys matches 1.. run function hc4:prob/storm_apply
