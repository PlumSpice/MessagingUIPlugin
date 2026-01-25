package com.AnonDex.MessagingUI.MsgUI;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.protocol.packets.interface_.CustomPageLifetime;
import com.hypixel.hytale.protocol.packets.interface_.CustomUIEventBindingType;
import com.hypixel.hytale.protocol.packets.interface_.Page;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.NameMatching;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.entity.entities.player.pages.InteractiveCustomUIPage;
import com.hypixel.hytale.server.core.ui.builder.EventData;
import com.hypixel.hytale.server.core.ui.builder.UICommandBuilder;
import com.hypixel.hytale.server.core.ui.builder.UIEventBuilder;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import org.jspecify.annotations.NonNull;

public class MsgUIPage extends InteractiveCustomUIPage<MsgUIPage.MsgEventData> {

    public String playerNameTemp;
    public String msgInputTemp;

    public MsgUIPage(@NonNull PlayerRef playerRef) {
        super(playerRef, CustomPageLifetime.CanDismissOrCloseThroughInteraction, MsgEventData.CODEC);
    }

    public static class MsgEventData {

        public String action;
        public String PlayerName;
        public String MsgInput;

        public static final BuilderCodec<MsgEventData> CODEC = BuilderCodec
                .builder(MsgEventData.class, MsgEventData::new)
                .append(
                        new KeyedCodec<>("Action", Codec.STRING),
                        (obj, value) -> obj.action = value,
                        obj -> obj.action
                )
                .add()
                .append(
                        new KeyedCodec<>("@PlayerName", Codec.STRING),
                        (obj, value) -> obj.PlayerName = value,
                        obj -> obj.PlayerName
                )
                .add()
                .append(
                        new KeyedCodec<>("@MsgInput", Codec.STRING),
                        (obj, value) -> obj.MsgInput = value,
                        obj -> obj.MsgInput
                )
                .add()
                .build();

        private MsgEventData() {
        }
    }

    @Override
    public void build(@NonNull Ref<EntityStore> ref,
                      @NonNull UICommandBuilder uiCommandBuilder,
                      @NonNull UIEventBuilder uiEventBuilder,
                      @NonNull Store<EntityStore> store) {

        uiCommandBuilder.append("Pages/MsgUIPage.ui");
        if (playerNameTemp == null) {
            playerNameTemp = "";
        }
        if (msgInputTemp == null) {
            msgInputTemp = "";
        }

        uiCommandBuilder.set("#NameInput.Value", playerNameTemp);
        uiCommandBuilder.set("#MsgInput.Value", msgInputTemp);

        uiEventBuilder.addEventBinding(
                CustomUIEventBindingType.Activating,
                "#SendButton",
                new EventData()
                        .append("Action", "Send")
                        .append("@PlayerName", "#NameInput.Value")
                        .append("@MsgInput", "#MsgInput.Value")
        );

        uiEventBuilder.addEventBinding(
                CustomUIEventBindingType.Activating,
                "#CancelButton",
                new EventData()
                        .append("Action", "Cancel")
        );

    }

    @Override
    public void handleDataEvent(@NonNull Ref<EntityStore> ref,
                                @NonNull Store<EntityStore> store,
                                @NonNull MsgEventData eventData)
    {
        //Self Player component
        Player player = store.getComponent(ref, Player.getComponentType());
        if (player == null) {
            return;
        }

        if ("Send".equals(eventData.action)) {

            String SelfName = player.getDisplayName();

            Universe universe = Universe.get();
            PlayerRef targetPlayerRef = universe.getPlayerByUsername(eventData.PlayerName, NameMatching.EXACT);
            if (targetPlayerRef != null) {
                targetPlayerRef.sendMessage(Message.raw("[" + SelfName + " -> " + eventData.PlayerName + "]: " + eventData.MsgInput));
                playerRef.sendMessage(Message.raw("Message sent to " + eventData.PlayerName + " Successfully!"));
            } else {
                playerNameTemp = eventData.PlayerName;
                msgInputTemp = eventData.MsgInput;

                //Reopen the UI with previous inputs
                player.getPageManager().openCustomPage(ref, store, this);

                playerRef.sendMessage(Message.raw("Player " + eventData.PlayerName + " not found!"));
                return;
            }
        }

        //CLose the UI
        player.getPageManager().setPage(ref, store, Page.None);
    }
}
