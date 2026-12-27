package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val ScreamsFromWithin = card("Screams from Within") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature gets -1/-1.\n" +
        "When enchanted creature dies, return this card from your graveyard to the battlefield."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = ModifyStats(-1, -1)
    }

    triggeredAbility {
        trigger = Triggers.attached.dies()
        effect = Effects.If(
            Conditions.SourceMatches(GameObjectFilter.Any.ownedByYou()),
            then = Effects.PutOntoBattlefieldFromGraveyard(EffectTarget.Self)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "52"
        artist = "Hugh Jamieson"
        flavorText = "There's no escaping an enemy that lives inside your head."
        imageUri = "https://cards.scryfall.io/normal/front/8/6/86c03b3c-5140-4577-a1aa-952986223a82.jpg?1783944442"
        ruling("2004-12-01", "If another player has gained control of Screams from Within, its triggered ability does nothing when it's put into a graveyard. Cards are always put into their owner's graveyard, but Screams from Within's ability looks for the card only in its controller's graveyard.")
        ruling("2005-08-01", "If Screams from Within returns to the battlefield from your graveyard, you choose the creature that Screams from Within enchants (just as you would for any Aura that you're putting onto the battlefield without casting it). If your opponent doesn't control any creatures, you must choose one of your creatures. If there's nothing at all that Screams from Within can enchant, it remains in your graveyard.")
    }
}
