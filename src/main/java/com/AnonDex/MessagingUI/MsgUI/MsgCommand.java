package com.AnonDex.MessagingUI.MsgUI;


import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.protocol.GameMode;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.NameMatching;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.arguments.system.DefaultArg;
import com.hypixel.hytale.server.core.command.system.arguments.system.OptionalArg;
import com.hypixel.hytale.server.core.command.system.arguments.system.RequiredArg;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgTypes;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractPlayerCommand;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import org.jspecify.annotations.NonNull;


public class MsgCommand extends AbstractPlayerCommand {

    private final OptionalArg<String> playerNameArg;
    private final OptionalArg<String> msgInputArg;

    public MsgCommand() {
        super("msg", "Command to Send Another Player Message", false);
        this.setPermissionGroup(GameMode.Adventure); // Allows the command to be used by anyone, not just OP

        playerNameArg = withOptionalArg("p", "Name of Receiver Player", ArgTypes.STRING);
        msgInputArg = withOptionalArg("m", "Message to Send", ArgTypes.STRING);
    }

    @Override
    protected void execute(@NonNull CommandContext commandContext,
                           @NonNull Store<EntityStore> store,
                           @NonNull Ref<EntityStore> ref,
                           @NonNull PlayerRef playerRef,
                           @NonNull World world)
    {
        Player player = store.getComponent(ref, Player.getComponentType());

        if(player == null) {
            return;
        }

        String playerName = playerNameArg.get(commandContext);
        String msgInput = msgInputArg.get(commandContext);

        if ( msgInput != null && msgInput.charAt(0) == '"' && msgInput.charAt(msgInput.length() - 1) == '"') {
            msgInput = msgInput.substring(1, msgInput.length() - 1);
        }

        MsgUIPage page = new MsgUIPage(playerRef);

        if (playerName != null && msgInput != null) {
            sendPrivateMessage(playerName, msgInput, player, playerRef);
            return;

        } else if (playerName != null) {
            page.playerNameTemp = playerName;
        }
        else if (msgInput != null) {
            page.msgInputTemp = msgInput;
        }
        player.getPageManager().openCustomPage(ref, store, page);
    }

    private void sendPrivateMessage(String playerName, String msgInput, Player player, PlayerRef playerRef) {

        String SelfName = player.getDisplayName();

        Universe universe = Universe.get();
        PlayerRef targetPlayerRef = universe.getPlayerByUsername(playerName, NameMatching.EXACT);

        if (targetPlayerRef != null) {
            targetPlayerRef.sendMessage(Message.raw("[" + SelfName + " -> " + playerName + "]: " + msgInput));
            playerRef.sendMessage(Message.raw("Message sent to " + playerName + " Successfully!"));
        }
        else {
            playerRef.sendMessage(Message.raw("Player " + playerName + " not found!"));
        }
    }


}
