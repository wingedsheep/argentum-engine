package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val BumiSFeastLecture = card("Bumi's Feast Lecture") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery — Lesson"
    oracleText = "Create a Food token. Then earthbend X, where X is twice the number of Foods you control. (A Food " +
        "token is an artifact with \"{2}, {T}, Sacrifice this token: You gain 3 life.\" To earthbend X, " +
        "target land you control becomes a 0/0 creature with haste that's still a land. Put X +1/+1 " +
        "counters on it. When it dies or is exiled, return it to the battlefield tapped.)"

    spell {
        val t = target(TargetFilter.LandYouControl)
        effect = Effects.CreateFood() then
            Effects.Earthbend(
                DynamicAmounts.battlefield(Player.You, GameObjectFilter.Permanent.withSubtype("Food")).count() * 2,
                t
            )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "133"
        artist = "Tomoyo Asatani"
        imageUri = "https://cards.scryfall.io/normal/front/f/2/f29ba4cb-112a-4065-883b-94d1e154b83f.jpg?1783904816"
        ruling("2025-10-02", "If a land was animated by earthbend and would go to any zone other than the graveyard or exile, it will not be returned to the battlefield by the delayed triggered ability created by earthbend.")
        ruling("2025-10-02", "You may target a land that is already a creature, perhaps because of a previous earthbend ability. The land will get the +1/+1 counters, gain haste, and have its base power and toughness set to 0/0.")
        ruling("2025-10-02", "Whatever you do, don't eat the delicious cards.")
        ruling("2025-10-02", "If an effect refers to a Food, it means any Food artifact, not just a Food artifact token. For example, you can sacrifice Tough Cookie (an Artifact Creature — Food Golem) to activate Bosco, Just a Bear's ability (an ability with \"Sacrifice a Food\" in its cost). You can't sacrifice a Food to pay multiple costs. For example, you can't sacrifice a Food token to activate its own ability and also to activate Bosco, Just a Bear's ability.")
        ruling("2025-10-02", "Earthbend doesn't give the land you control a color. As most lands are colorless, in most cases the resulting land creature will also be colorless.")
        ruling("2025-10-02", "If the targeted land becomes an illegal target before the spell or ability that includes earthbend resolves, earthbend does nothing. If the spell or ability didn't have other targets, it won't resolve.")
        ruling("2025-10-02", "Some spells and abilities that create Food tokens may require targets. If each target chosen is an illegal target as that spell or ability tries to resolve, it won't resolve. You won't create any Food tokens.")
        ruling("2025-10-02", "\"Earthbend N\" means \"Target land you control becomes a 0/0 land creature with haste in addition to its other types. Put N +1/+1 counters on it. When it dies or is exiled, return it to the battlefield tapped under your control.\"")
        ruling("2025-10-02", "Food is an artifact type. Even though it appears on some creatures, it's never a creature type.")
        ruling("2025-10-02", "The land will retain any other types, subtypes, or supertypes it previously had. It will also retain any mana abilities it had as a result of those subtypes. For example, a Forest that's turned into a creature this way can still be tapped for {G}.")
    }
}
