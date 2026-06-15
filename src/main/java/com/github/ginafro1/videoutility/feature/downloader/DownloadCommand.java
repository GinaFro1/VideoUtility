package com.github.ginafro1.videoutility.feature.downloader;

import com.github.ginafro1.videoutility.command.VUCommand;
import com.github.ginafro1.videoutility.init.RegisterCommand;
import com.github.ginafro1.videoutility.utils.ChatUtils;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;

import java.util.Collections;
import java.util.List;

@RegisterCommand
public class DownloadCommand extends VUCommand {
    @Override
    public String getName() {
        return "vudownload";
    }

    @Override
    public List<String> getAliases() {
        return Collections.singletonList("vud");
    }

    @Override
    public String getUsage() {
        return "/" + getName();
    }

    @Override
    public void execute(ICommandSender sender, String[] args) throws CommandException {
        if(!(sender instanceof EntityPlayerSP) && args.length < 1) return;
        ChatUtils.sendMessage(VidDownloader.download(args[0]));
    }
}
