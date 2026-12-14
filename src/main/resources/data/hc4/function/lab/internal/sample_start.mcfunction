scoreboard players set #n hc4.sys 0
scoreboard players set #count0 hc4.sys 0
scoreboard players set #count1 hc4.sys 0
scoreboard players set #count2 hc4.sys 0
scoreboard players set #count3 hc4.sys 0
scoreboard players set #count4 hc4.sys 0
scoreboard players set #count5 hc4.sys 0
scoreboard players set #count6 hc4.sys 0
scoreboard players set #count7 hc4.sys 0
scoreboard players set #count8 hc4.sys 0
scoreboard players set #count9 hc4.sys 0
scoreboard players set #count10 hc4.sys 0
scoreboard players set #skipped hc4.sys 0
function hc4:lab/internal/sample_loop
tellraw @s {"translate":"hc5core.lab.sample","color":"gold"}
tellraw @s [{"translate":"hc5core.lab.count.normal","color":"gray"},{"score":{"name":"#count0","objective":"hc4.sys"}}]
tellraw @s [{"translate":"hc5core.lab.count.acechador","color":"yellow"},{"score":{"name":"#count1","objective":"hc4.sys"}}]
tellraw @s [{"translate":"hc5core.lab.count.emboscador","color":"dark_green"},{"score":{"name":"#count2","objective":"hc4.sys"}}]
tellraw @s [{"translate":"hc5core.lab.count.demoledor","color":"gold"},{"score":{"name":"#count3","objective":"hc4.sys"}}]
tellraw @s [{"translate":"hc5core.lab.count.cazador","color":"red"},{"score":{"name":"#count4","objective":"hc4.sys"}}]
tellraw @s [{"translate":"hc5core.lab.count.kamikaze","color":"dark_red"},{"score":{"name":"#count5","objective":"hc4.sys"}}]
tellraw @s [{"translate":"hc5core.lab.count.fantasma","color":"aqua"},{"score":{"name":"#count6","objective":"hc4.sys"}}]
tellraw @s [{"translate":"hc5core.lab.count.corruptor","color":"dark_purple"},{"score":{"name":"#count7","objective":"hc4.sys"}}]
tellraw @s [{"translate":"hc5core.lab.count.tempestad","color":"blue"},{"score":{"name":"#count8","objective":"hc4.sys"}}]
tellraw @s [{"translate":"hc5core.lab.count.flashbang","color":"white"},{"score":{"name":"#count9","objective":"hc4.sys"}}]
tellraw @s [{"translate":"hc5core.lab.count.singularidad","color":"light_purple"},{"score":{"name":"#count10","objective":"hc4.sys"}}]
execute if score #skipped hc4.sys matches 1.. run tellraw @s [{"translate":"hc5core.lab.none","color":"gray"},{"score":{"name":"#skipped","objective":"hc4.sys"}}]
