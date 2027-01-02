execute unless score #lab hc4.sys matches 1 run return run tellraw @s {"translate":"hc5core.lab.prepareAI","color":"red"}
tellraw @s {"translate":"hc5core.lab.permanent","color":"yellow"}
tellraw @s [{"translate":"hc5core.lab.leaves","color":"green","underlined":true,"clickEvent":{"action":"run_command","value":"/function hc5:lab/ia/hojas"}},{"translate":"hc5core.lab.leavesHint"}]
tellraw @s [{"translate":"hc5core.lab.wall","color":"red","underlined":true,"clickEvent":{"action":"run_command","value":"/function hc5:lab/ia/muro"}},{"translate":"hc5core.lab.wallHint"}]
tellraw @s [{"translate":"hc5core.lab.hall","color":"gold","underlined":true,"clickEvent":{"action":"run_command","value":"/function hc5:lab/ia/pasillo"}},{"translate":"hc5core.lab.hallHint"}]
tellraw @s {"translate":"hc5core.lab.back","color":"aqua","underlined":true,"clickEvent":{"action":"run_command","value":"/hc5_ia"}}
