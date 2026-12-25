package com.wingedsheep.mtg.sets.definitions.otc.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val BackInTown = card("Back in Town") {
    manaCost = "{X}{2}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Return X target outlaw creature cards from your graveyard to the battlefield. (Assassins, " +
        "Mercenaries, Pirates, Rogues, and Warlocks are outlaws.)"

    spell {
        targets(
            TargetFilter(GameObjectFilter.Creature.withAnyOfSubtypes(Subtype.OUTLAW_TYPES).ownedByYou(), zone = Zone.GRAVEYARD),
            exactly = DynamicAmounts.castX()
        )
        effect = Effects.Pipeline {
            move(gather(CardSource.ChosenTargets), CardDestination.ToZone(Zone.BATTLEFIELD))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "18"
        artist = "Greg Staples"
        flavorText = "\"Well, there's a good day's work ruined.\"\n—Erin Nath, Omenport gravedigger"
        imageUri = "https://cards.scryfall.io/normal/front/3/9/393a864c-caa0-4030-b8bd-be0bb967eb72.jpg?1783911966"
        ruling("2024-04-12", "Outlaw is not a creature type. If an effect asks you to choose a creature type, you can’t choose outlaw.")
        ruling("2024-04-12", "A card, spell, or permanent is an outlaw if it has the Assassin, Mercenary, Pirate, Rogue, or Warlock creature type. It doesn’t matter if it has more than one of those creature types; as long as it has at least one, it’s an outlaw.")
        ruling("2024-04-12", "If an ability refers to an outlaw or whether a player controls an outlaw, it’s referring only to permanents with one or more of the creature types specified above. Notably, it’s not referring to any spell or card not on the battlefield. However, other abilities may refer to an “outlaw spell” or “outlaw card” in a zone other than the battlefield. Those abilities refer to spells and cards with one or more of the specified creature types.")
    }
}
