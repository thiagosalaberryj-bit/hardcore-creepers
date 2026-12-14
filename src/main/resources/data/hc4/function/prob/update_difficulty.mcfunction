execute if score #override hc4.sys matches -1 if score #auto_appearance hc4.sys matches 0..500 run scoreboard players operation #appearance_d hc4.sys = #auto_appearance hc4.sys
execute if score #override hc4.sys matches 0..500 run scoreboard players operation #appearance_d hc4.sys = #override hc4.sys
scoreboard players operation #d hc4.sys = #appearance_d hc4.sys
execute if score #override hc4.sys matches -1 if score #auto_stats hc4.sys matches 0..250 run scoreboard players operation #d hc4.sys = #auto_stats hc4.sys
execute if score #override hc4.sys matches -1 run scoreboard players operation #d hc4.sys < #stat_cap hc4.sys
execute if score #d hc4.sys matches 251.. run scoreboard players set #d hc4.sys 250
execute if score #core hc4.sys matches 1 run hc5core_sync
