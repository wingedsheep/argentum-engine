package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CounterRemovalAmount
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PreventDamageByRemovingCounter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SekkiSeasonsGuide = card("Sekki, Seasons' Guide") {
    manaCost = "{5}{G}{G}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Spirit"
    power = 0
    toughness = 0
    oracleText = "Sekki enters with eight +1/+1 counters on it.\n" +
        "If damage would be dealt to Sekki, prevent that damage, remove that many +1/+1 counters from Sekki, and create that many 1/1 colorless Spirit creature tokens.\n" +
        "Sacrifice eight Spirits: Return this card from your graveyard to the battlefield."

    replacementEffect(EntersWithCounters(CounterType.PLUS_ONE_PLUS_ONE, 8, selfOnly = true))

    replacementEffect(
        PreventDamageByRemovingCounter(
            removalAmount = CounterRemovalAmount.EqualToDamage,
            onDamage = Effects.CreateToken(
                count = DynamicAmounts.wouldBeDamage(),
                power = 1,
                toughness = 1,
                creatureTypes = setOf("Spirit"),
                imageUri = "https://cards.scryfall.io/normal/front/0/8/082c3bad-3fea-4c3f-8263-4b16139bb32a.jpg?1783937532"
            )
        )
    )

    activatedAbility {
        cost = Costs.SacrificeMultiple(8, GameObjectFilter.Permanent.withSubtype("Spirit"))
        effect = Effects.Move(EffectTarget.Self, Zone.BATTLEFIELD, fromZone = Zone.GRAVEYARD)
        activateFromZone = Zone.GRAVEYARD
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "148"
        artist = "Kev Walker"
        imageUri = "https://cards.scryfall.io/normal/front/9/8/9883e973-54c3-4bec-91d8-22f2829cdfa2.jpg?1783944133"
        ruling("2005-06-01", "Increasing Sekki's toughness with a card like Indomitable Will allows Sekki to prevent damage and make tokens even it if has no +1/+1 counters to be removed.")
        ruling("2005-06-01", "Creature tokens are put onto the battlefield even if there are no more +1/+1 counters to remove. For example, attempting to deal 9 damage to Sekki causes its replacement effect to 1) prevent the 9 damage, 2) remove all eight of the +1/+1 counters, and 3) put nine Spirit creature tokens onto the battlefield.")
        ruling("2005-06-01", "Damage that can't be prevented still causes counters to be removed from Sekki and puts creature tokens onto the battlefield.")
        ruling("2005-08-01", "You can sacrifice any eight Spirits to pay for Sekki's activated ability, not just the Spirit creature tokens.")
    }
}
