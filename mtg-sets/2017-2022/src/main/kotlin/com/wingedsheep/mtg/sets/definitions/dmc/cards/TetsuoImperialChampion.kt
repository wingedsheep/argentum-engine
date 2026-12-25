package com.wingedsheep.mtg.sets.definitions.dmc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mode
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.ModalEffect
import com.wingedsheep.sdk.scripting.references.Player

val TetsuoImperialChampion = card("Tetsuo, Imperial Champion") {
    manaCost = "{U}{B}{R}"
    colorIdentity = "UBR"
    typeLine = "Legendary Creature — Human Samurai"
    power = 3
    toughness = 3
    oracleText = "Whenever Tetsuo attacks, if it's equipped, choose one —\n" +
        "• Tetsuo deals damage equal to the greatest mana value among Equipment attached to it to any " +
        "target.\n" +
        "• You may cast an instant or sorcery spell from your hand with mana value less than or equal to " +
        "the greatest mana value among Equipment attached to Tetsuo without paying its mana cost."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        interveningIf = Conditions.SourceMatches(GameObjectFilter.Any.equipped())
        val highest = DynamicAmounts.battlefield(Player.Each, GameObjectFilter.Artifact.withSubtype("Equipment").attachedToSource()).maxManaValue()
        effect = ModalEffect.chooseOne(
            mode("Deal damage to any target") {
                val victim = target(Targets.Any)
                effect = Effects.DealDamage(highest, victim)
            },
            mode("Cast an instant or sorcery from your hand for free") {
                effect = Effects.Pipeline {
                    val hand = gather(Zone.HAND)
                    castOneForFree(hand, GameObjectFilter.InstantOrSorcery.manaValueAtMostDynamic(highest))
                }
            }
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "44"
        artist = "Lius Lasahido"
        imageUri = "https://cards.scryfall.io/normal/front/5/1/51c523cd-78b0-438f-bba5-19160f648d5f.jpg?1783921460"
        ruling("2022-09-09", "If Tetsuo isn't equipped when it's declared as an attacking creature, the ability won't trigger. If Tetsuo isn't equipped when the ability resolves, the ability won't do anything.")
    }
}
