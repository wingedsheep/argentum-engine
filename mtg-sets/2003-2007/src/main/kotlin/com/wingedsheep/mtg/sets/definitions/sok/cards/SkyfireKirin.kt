package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SkyfireKirin = card("Skyfire Kirin") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Kirin Spirit"
    power = 3
    toughness = 3
    oracleText = "Flying\n" +
        "Whenever you cast a Spirit or Arcane spell, you may gain control of target creature with that spell's mana value until end of turn."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withAnySubtype("Spirit", "Arcane"))
        optional = true
        val t = target(TargetFilter.Creature.manaValueEqualsDynamic(DynamicAmounts.triggeringSpellManaValue()))
        effect = Effects.GainControl(t, Duration.EndOfTurn)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "113"
        artist = "Tsutomu Kawade"
        flavorText = "Its fiery visitation burns away the fog of war and dissipates the ties of loyalty."
        imageUri = "https://cards.scryfall.io/normal/front/2/d/2d425562-3f0f-4aa3-a761-48ba445b8380.jpg?1783944143"
        ruling("2005-06-01", "If the Spirit or Arcane spell has {X} in the mana cost, then you use the value of {X} on the stack. For example, Shining Shoal costs {X}{W}{W}. If you choose X = 2, then Shining Shoal's mana value is 4. Shining Shoal also has an ability that says \"You may exile a white card with mana value X from your hand rather than pay Shining Shoal's mana cost\"; if you choose to pay the alternative cost and exile a card with mana value 2, then X is 2 while Shining Shoal is on the stack and its mana value is 4.")
    }
}
