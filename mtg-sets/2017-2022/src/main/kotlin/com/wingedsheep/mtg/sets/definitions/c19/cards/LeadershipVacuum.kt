package com.wingedsheep.mtg.sets.definitions.c19.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LeadershipVacuum = card("Leadership Vacuum") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Target player returns each commander they control from the battlefield to the command zone.\n" +
        "Draw a card."

    spell {
        val t = target(Targets.Player)
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Permanent.commander().targetPlayerControls(t)),
            Effects.Move(EffectTarget.IterationEntity, Zone.COMMAND),
        ) then Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "9"
        artist = "Johan Grenier"
        flavorText = "\"While they scramble to fill the sudden vacancy at the top, we strike.\"\n—Sedris, the Traitor King"
        imageUri = "https://cards.scryfall.io/normal/front/4/f/4fa953a9-171c-4532-a352-40ce27eed3c4.jpg?1783932812"
        ruling("2019-08-23", "The \"commander tax\" increases based on how many times a commander was cast from the command zone, not how many times it was put there as a result of Commander rules. The returned commander will cost more to cast again even though it was put directly into the command zone.")
        ruling("2019-08-23", "Leadership Vacuum targets the player, not their creatures. A commander with hexproof or protection from blue may be returned this way.")
        ruling("2019-08-23", "You'll draw a card even if the target player controls no commanders as Leadership Vacuum resolves.")
    }
}
