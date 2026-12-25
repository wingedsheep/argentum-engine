package com.wingedsheep.mtg.sets.definitions.soc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyLifeGain
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.references.Player

val PestRescuer = card("Pest Rescuer") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Dryad Druid"
    power = 2
    toughness = 2
    oracleText = "At the beginning of each upkeep, if you don't control a Pest creature token, create a 1/1 black " +
        "and green Pest creature token with \"When this token dies, you gain 1 life.\"\n" +
        "If you would gain life, you gain that much life plus 1 instead."

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.UPKEEP)
        interveningIf = Conditions.Not(Conditions.YouControlAtLeast(1, GameObjectFilter.Creature.withSubtype("Pest").token()))
        effect = Effects.CreateToken(
            power = 1, toughness = 1, count = 1,
            creatureTypes = setOf("Pest"),
            colors = setOf(Color.BLACK, Color.GREEN),
            triggeredAbilities = listOf(
                TriggeredAbility.create(
                    trigger = Triggers.self.dies(),
                    effect = Effects.GainLife(1)
                )
            ),
            imageUri = "https://cards.scryfall.io/normal/front/c/7/c72ceae7-72d6-41dc-82cc-b86e845d7aa6.jpg?1783903568"
        )
    }

    replacementEffect(ModifyLifeGain(multiplier = 1, modifier = 1, appliesTo = EventPattern.LifeGainEvent(player = Player.You)))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "42"
        artist = "Justine Cruz"
        flavorText = "\"The bites and scratches are worth it.\""
        imageUri = "https://cards.scryfall.io/normal/front/1/f/1f2a066a-7bcd-4e9d-8e52-0769cd6c8124.jpg?1783903854"
        ruling("2026-03-20", "Pest Rescuer's first ability checks at the moment it would trigger to see if you control any Pest creature tokens. If you do, the ability won't trigger at all. If it does trigger, the ability will check again as it tries to resolve. If you control any Pest creature tokens at that time, the ability won't resolve and none of its effects will happen.")
        ruling("2026-03-20", "If you gain an amount of life \"for each\" of something or \"equal to the number\" of something, that life is gained as one event and the last ability of Pest Rescuer applies only once.")
        ruling("2026-03-20", "Each creature with lifelink dealing combat damage causes a separate life-gaining event. For example, if two creatures you control with lifelink deal combat damage at the same time, Pest Rescuer's last ability will apply twice. However, if a single creature you control with lifelink deals combat damage to multiple creatures, players, planeswalkers, and/or battles at the same time (perhaps because it has trample or was blocked by more than one creature), the ability will apply only once.")
        ruling("2026-03-20", "If you control two Pest Rescuers and you would gain life, you gain that much life plus 2. A third Pest Rescuer has you gain that much life plus 3, and so on.")
    }
}
