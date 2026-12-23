package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.effects.EffectChoice
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val NaturesBlessing = card("Nature's Blessing") {
    manaCost = "{2}{G}{W}"
    colorIdentity = "WG"
    typeLine = "Enchantment"
    oracleText = "{G}{W}, Discard a card: Put a +1/+1 counter on target creature or that creature gains banding, " +
        "first strike, or trample. (This effect lasts indefinitely. Any creatures with banding, and up to " +
        "one without, can attack in a band. Bands are blocked as a group. If any creatures with banding a " +
        "player controls are blocking or being blocked by a creature, that player divides that creature's " +
        "combat damage, not its controller, among any of the creatures it's being blocked by or is blocking.)"

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{G}{W}"), Costs.DiscardCard)
        val creature = target(TargetFilter.Creature)
        effect = Effects.ChooseAction(
            listOf(
                EffectChoice("Put a +1/+1 counter on it", Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, creature)),
                EffectChoice("Gain banding", Effects.GrantKeyword(Keyword.BANDING, creature, Duration.Permanent)),
                EffectChoice("Gain first strike", Effects.GrantKeyword(Keyword.FIRST_STRIKE, creature, Duration.Permanent)),
                EffectChoice("Gain trample", Effects.GrantKeyword(Keyword.TRAMPLE, creature, Duration.Permanent)),
            )
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "110"
        artist = "Sandra Everingham"
        flavorText = "\"Be open to the blessings, whatever their form.\"\n—Kaysa, Elder Druid of the Juniper Order"
        imageUri = "https://cards.scryfall.io/normal/front/5/b/5ba0e677-361d-4e03-9c2c-018d1c383456.jpg?1783947166"
        ruling("2008-10-01", "This ability has no duration. The affected creature will have banding, first strike, or trample until the game ends, it leaves the battlefield, or some other effect causes it to lose its abilities.")
    }
}
