package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CopyExceptions
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val UnstableShapeshifter = card("Unstable Shapeshifter") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Shapeshifter"
    power = 0
    toughness = 1
    oracleText = "Whenever another creature enters, this creature becomes a copy of that creature, except it has " +
        "this ability."

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Creature).enters()
        effect = Effects.EachPermanentBecomesCopyOfTarget(
            target = EffectTarget.TriggeringEntity,
            affected = EffectTarget.Self,
            exceptions = CopyExceptions(retainResolvingTriggeredAbility = true)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "100"
        artist = "Terese Nielsen"
        flavorText = "\"In a world of untruths, the living lie rules.\"\n—Oracle *en*-Vec"
        imageUri = "https://cards.scryfall.io/normal/front/8/4/84e8cbd4-f49d-420d-a027-3be64ca58989.jpg?1783946647"
        ruling("2008-08-01", "The ability is granted as part of the copy effect, which means it will be removed by any effects that would remove abilities regardless of when the effect was created.")
        ruling("2008-08-01", "If an Unstable Shapeshifter is on the battlefield when another Unstable Shapeshifter enters, the first one gets the second one's triggered ability, so it will copy the next creature that enters twice. It will only do so the next time a creature enters, because the second \"becomes a copy\" effect to resolve will erase the extra triggered ability.")
        ruling("2004-10-04", "The copy effect is not targeted.")
        ruling("2004-10-04", "If a creature enters that has some characteristic or ability set when it enters, the copy does not get to make that choice (because it is not entering. All values are zero and all checks for choices consider the choice not to have been made.")
        ruling("2004-10-04", "If the creature has power/toughness that is continuously recalculated, so does this copy of it.")
        ruling("2004-10-04", "When it changes \"shape\" to a new creature, any \"enters\" abilities of the creature do not trigger.")
    }
}
