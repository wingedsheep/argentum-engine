package com.wingedsheep.mtg.sets.definitions.c13.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CurseOfShallowGraves = card("Curse of Shallow Graves") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Aura Curse"
    oracleText = "Enchant player\n" +
        "Whenever a player attacks enchanted player with one or more creatures, that attacking player may " +
        "create a tapped 2/2 black Zombie creature token."

    auraTarget = Targets.Player

    triggeredAbility {
        trigger = Triggers.player(Player.EnchantedPlayer).isAttacked()
        val attacker = EffectTarget.PlayerRef(Player.TriggeringPlayer)
        effect = Effects.May(
            Effects.CreateToken(
                power = 2,
                toughness = 2,
                colors = setOf(Color.BLACK),
                creatureTypes = setOf("Zombie"),
                tapped = true,
                controller = attacker,
                imageUri = "https://cards.scryfall.io/normal/front/5/e/5e16386a-d478-475b-8e9b-edef62cae02b.jpg?1791637181",
            ),
            decisionMaker = attacker,
            prompt = "Create a tapped 2/2 black Zombie creature token?",
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "71"
        artist = "Karla Ortiz"
        imageUri = "https://cards.scryfall.io/normal/front/8/4/849996e2-fb62-428f-88f1-4ac419617395.jpg?1783939678"
        ruling("2013-10-17", "Curse is an enchantment type, not a creature type (or any other kind of subtype).")
        ruling("2013-10-17", "Each of the Curses can be attached to any player, including the player who cast the Curse.")
        ruling("2013-10-17", "A Curse spell targets the player it will enchant like any other Aura spell, and a Curse stays on the battlefield like any other Aura. If the enchanted player gains protection from the Curse’s color (or any other characteristic the Curse has), the Curse will be put into its owner’s graveyard.")
        ruling("2013-10-17", "The ability won’t trigger when a creature attacks a planeswalker controlled by the enchanted player.")
        ruling("2013-10-17", "The Curse subtype has no inherent rules meaning, but two cards in the Innistrad set (Bitterheart Witch and Witchbane Orb) refer to Curses.")
    }
}
