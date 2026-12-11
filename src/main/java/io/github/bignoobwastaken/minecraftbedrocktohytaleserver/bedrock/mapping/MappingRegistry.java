package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.mapping;


import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.mapping.manager.BlockMapper;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.mapping.manager.FluidMapper;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.mapping.manager.ItemMapper;
import lombok.Getter;

@Getter
public class MappingRegistry {
    public static final MappingRegistry INSTANCE = new MappingRegistry();

    private final BlockMapper blockMapper;
    private final FluidMapper fluidMapper;
    private final ItemMapper itemMapper;

    {
        this.blockMapper = new BlockMapper();
        this.fluidMapper = new FluidMapper();
        this.itemMapper = new ItemMapper();
        blockMapper.loadMappings();
        fluidMapper.loadMappings();
        itemMapper.loadMappings();
    }

    private MappingRegistry() {}
}
