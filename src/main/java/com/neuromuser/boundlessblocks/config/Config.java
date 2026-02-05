package com.neuromuser.boundlessblocks.config;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Config {
    public int craftStacksCount = 9;
    public boolean showCanBeInfiniteTooltips = true;
    public boolean allowUnpacking = true;
    public boolean removePickedBlocks = true;
    private final String DEFAULT_ALLOWED = "planks,log,wood,stripped,stem,hyphae,bamboo,stone,cobblestone,mossy,smooth,polished,chiseled,cut,bricks,tile,terracotta,concrete,wool,sandstone,prismarine,purpur,quartz,blackstone,deepslate,tuff,calcite,granite,diorite,andesite,basalt,netherrack,soul_sand,mud,clay,sand,gravel,slab,stairs,fence,wall,glass,dirt,grass_block,podzol,mycelium,coarse_dirt,rooted_dirt,snow,ice,packed_ice,blue_ice,end_stone,nylium,packed_mud,mud_bricks";
    private final String DEFAULT_BLACKLIST = "diamond,netherite,gold,iron,emerald,lapis,redstone,coal,copper,amethyst,raw_,debris,obsidian,crying_obsidian,lodestone,chest,shulker,barrel,hopper,dispenser,dropper,furnace,blast_furnace,smoker,anvil,enchanting_table,beacon,conduit,stone_cutter,end_portal,kelp,potted_,wall_,waystone";

    public List<String> allowedKeywords = new ArrayList<>(Arrays.asList(DEFAULT_ALLOWED.split(",")));
    public List<String> blacklistedKeywords = new ArrayList<>(Arrays.asList(DEFAULT_BLACKLIST.split(",")));
}
