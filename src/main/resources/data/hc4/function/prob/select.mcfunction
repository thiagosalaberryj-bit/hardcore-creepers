execute if score #core hc4.sys matches 1 run return run execute store result score #chosen hc4.sys run hc5core_choose
execute store result score #roll hc4.sys run random value 1..10000
scoreboard players set #chosen hc4.sys -1
execute if score #chosen hc4.sys matches -1 if score #roll hc4.sys <= #b0 hc4.sys run scoreboard players set #chosen hc4.sys 0
execute if score #chosen hc4.sys matches -1 if score #roll hc4.sys <= #b1 hc4.sys run scoreboard players set #chosen hc4.sys 1
execute if score #chosen hc4.sys matches -1 if score #roll hc4.sys <= #b2 hc4.sys run scoreboard players set #chosen hc4.sys 2
execute if score #chosen hc4.sys matches -1 if score #roll hc4.sys <= #b3 hc4.sys run scoreboard players set #chosen hc4.sys 3
execute if score #chosen hc4.sys matches -1 if score #roll hc4.sys <= #b4 hc4.sys run scoreboard players set #chosen hc4.sys 4
execute if score #chosen hc4.sys matches -1 if score #roll hc4.sys <= #b5 hc4.sys run scoreboard players set #chosen hc4.sys 5
execute if score #chosen hc4.sys matches -1 if score #roll hc4.sys <= #b6 hc4.sys run scoreboard players set #chosen hc4.sys 6
execute if score #chosen hc4.sys matches -1 if score #roll hc4.sys <= #b7 hc4.sys run scoreboard players set #chosen hc4.sys 7
execute if score #chosen hc4.sys matches -1 run scoreboard players set #chosen hc4.sys 8
execute if score #chosen hc4.sys matches 1..8 store result score #flashbang_roll hc4.sys run random value 1..5
execute if score #chosen hc4.sys matches 1..8 if score #flashbang_roll hc4.sys matches 1 run scoreboard players set #chosen hc4.sys 9
