package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Baru, Fist of Krosa — Future Sight #142
 * {3}{G}{G} · Legendary Creature — Human Druid · 4/4
 *
 * Whenever a Forest enters, green creatures you control get +1/+1 and gain trample until end of turn.
 * Grandeur — Discard another card named Baru, Fist of Krosa: Create an X/X green Wurm creature token,
 * where X is the number of lands you control.
 *
 * The trigger watches any player's Forests (by subtype, so nonbasic Forests count too — Tourach's
 * Chant's trigger shape); the green-creature group is snapshotted as it resolves (Anax and Cymede's
 * overrun pattern narrowed to green). Grandeur draws its discard from hand, so the Baru on the
 * battlefield is never a candidate and "another" holds (Korlash's shape). The Wurm's X is read once
 * at resolution by [Effects.CreateDynamicToken] (Kura's mode), matching the ruling.
 */
val BaruFistOfKrosa = card("Baru, Fist of Krosa") {
    manaCost = "{3}{G}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Human Druid"
    power = 4
    toughness = 4
    oracleText = "Whenever a Forest enters, green creatures you control get +1/+1 and gain trample until end of turn.\n" +
        "Grandeur — Discard another card named Baru, Fist of Krosa: Create an X/X green Wurm creature token, " +
        "where X is the number of lands you control."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Land.withSubtype(Subtype.FOREST)).enters()
        effect = Patterns.Group.pumpAndGrantToAll(
            power = 1,
            toughness = 1,
            keyword = Keyword.TRAMPLE,
            filter = GroupFilter(GameObjectFilter.Creature.withColor(Color.GREEN).youControl())
        )
        description = "Whenever a Forest enters, green creatures you control get +1/+1 and gain trample until end of turn."
    }

    activatedAbility {
        cost = Costs.Discard(GameObjectFilter.Any.named("Baru, Fist of Krosa"))
        effect = Effects.CreateDynamicToken(
            dynamicPower = DynamicAmounts.landsYouControl(),
            dynamicToughness = DynamicAmounts.landsYouControl(),
            colors = setOf(Color.GREEN),
            creatureTypes = setOf("Wurm"),
            imageUri = "https://cards.scryfall.io/normal/front/6/4/6476a5e8-938d-4ca8-bb45-725ab1bd4a38.jpg?1796042258"
        )
        description = "Grandeur — Discard another card named Baru, Fist of Krosa: Create an X/X green Wurm " +
            "creature token, where X is the number of lands you control."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "142"
        artist = "Lucio Parrillo"
        imageUri = "https://cards.scryfall.io/normal/front/1/a/1a74fcde-7685-402c-9b2a-245aa75d75c1.jpg?1783943096"
        ruling(
            "2007-05-01",
            "The first ability triggers when a Forest enters under any player's control, but only your creatures get the bonus."
        )
        ruling(
            "2007-05-01",
            "The size of the Wurm token is determined when the activated ability resolves. It won't change as the number of lands you control changes."
        )
    }
}
