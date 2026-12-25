package com.wingedsheep.mtg.sets.definitions.afc.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ImmovableRod = card("Immovable Rod") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Artifact"
    oracleText = "You may choose not to untap this artifact during your untap step.\n" +
        "Whenever this artifact becomes untapped, venture into the dungeon.\n" +
        "{3}{W}, {T}: For as long as this artifact remains tapped, another target permanent loses all " +
        "abilities and can't attack or block."

    flags(AbilityFlag.MAY_NOT_UNTAP)

    triggeredAbility {
        trigger = Triggers.self.becomesUntapped()
        effect = Effects.VentureIntoTheDungeon()
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}{W}"), Costs.Tap)
        val other = target(TargetFilter.Permanent.other())
        val duration = Duration.WhileSourceTapped("this artifact")
        effect = Effects.RemoveAllAbilities(other, duration) then Effects.CantAttackOrBlock(other, duration)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "7"
        artist = "Jakub Kasper"
        imageUri = "https://cards.scryfall.io/normal/front/2/1/214c87be-7ce3-48a0-b2eb-26eff75636c9.jpg?1783926258"
        ruling("2021-07-23", "If you somehow venture into the dungeon while a room's ability is on the stack, you will continue on in the dungeon. If you're already in the last room, complete that dungeon and start a new one.")
        ruling("2021-07-23", "Moving into a dungeon room will cause its room ability to trigger.")
        ruling("2021-07-23", "If you target an Aura with Immovable Rod's last ability, it will lose its enchant ability and be put into its owner's graveyard because it can't legally enchant anything. An Equipment that loses its abilities loses its equip ability, so you won't be able to move it that way, but it will stay attached to the creature it's equipping, if any.")
        ruling("2021-07-23", "Choosing the dungeon or room to venture into is part of resolving the venture into the dungeon keyword action. Once that choice is made, players may not respond until after the appropriate room ability has triggered.")
        ruling("2021-07-23", "To venture into the dungeon, a player moves their venture marker into the next room of the dungeon they are currently in. If they aren't currently in a dungeon, that player instead chooses a dungeon card from outside the game, puts it into the command zone, and moves their venture marker onto the first room.")
        ruling("2021-07-23", "Some abilities still work even if they have been removed. Specifically, static abilities that change an object's types or change an object's colors will still apply even if those abilities are lost.")
        ruling("2021-07-23", "A player may only have one dungeon in the command zone at a time.")
        ruling("2021-07-23", "Dungeon cards are not part of a player's deck or sideboard. In both constructed and limited formats, players can use any dungeon card when they venture into the dungeon.")
        ruling("2021-07-23", "Once you resolve the last room ability of a dungeon, that dungeon is now completed and is removed from the game.")
        ruling("2021-07-23", "If a creature has a characteristic-defining ability that sets its power and/or toughness loses that ability, the power and/or toughness (as appropriate) become 0.")
        ruling("2021-07-23", "The player venturing into the dungeon chooses which dungeon they will venture into. They may choose a dungeon that they have already completed this game.")
        ruling("2021-07-23", "You can only move forward (well, downward) in a dungeon, never backwards or sideways.")
        ruling("2021-07-23", "Dungeons are removed from the game as a state-based action.")
    }
}
