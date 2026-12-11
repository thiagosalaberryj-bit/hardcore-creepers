$execute store result score #variant_fits hc4.sys run hc5core_fits $(scale)
execute if score #variant_fits hc4.sys matches 1 run function hc4:variant/normal
