tag @s remove hc4_measuring
execute store result score @s hc4.after run data get entity @s Health 10
tellraw @s [{"translate":"hc5core.lab.initial"},{"score":{"name":"@s","objective":"hc4.before"}},{"translate":"hc5core.lab.final"},{"score":{"name":"@s","objective":"hc4.after"}},{"translate":"hc5core.lab.damage"},{"score":{"name":"@s","objective":"hc4.damage"}},{"translate":"hc5core.lab.deaths"},{"score":{"name":"@s","objective":"hc4.deaths"}}]
tellraw @s {"translate":"hc5core.lab.accuracy","color":"gray"}
