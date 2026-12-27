package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ElephantMandrill = card("Elephant-Mandrill") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elephant Monkey"
    power = 3
    toughness = 2
    oracleText = "Reach\n" +
        "When this creature enters, each player creates a Food token. (It's an artifact with \"{2}, {T}, " +
        "Sacrifice this token: You gain 3 life.\")\n" +
        "At the beginning of combat on your turn, this creature gets +1/+1 until end of turn for each " +
        "artifact your opponents control."

    keywords(Keyword.REACH)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.ForEachPlayer(Player.Each, Effects.CreateFood())
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        val bonus = DynamicAmounts.battlefield(Player.EachOpponent, GameObjectFilter.Artifact).count()
        effect = Effects.ModifyStats(bonus, bonus, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "138"
        artist = "Takeuchi Moto"
        imageUri = "https://cards.scryfall.io/normal/front/a/2/a23d6283-c7a3-45a1-8c6b-cd806212d5e3.jpg?1783904813"
        ruling("2025-10-02", "Some spells and abilities that create Food tokens may require targets. If each target chosen is an illegal target as that spell or ability tries to resolve, it won't resolve. You won't create any Food tokens.")
        ruling("2025-10-02", "If an effect refers to a Food, it means any Food artifact, not just a Food artifact token. For example, you can sacrifice Tough Cookie (an Artifact Creature — Food Golem) to activate Bosco, Just a Bear's ability (an ability with \"Sacrifice a Food\" in its cost). You can't sacrifice a Food to pay multiple costs. For example, you can't sacrifice a Food token to activate its own ability and also to activate Bosco, Just a Bear's ability.")
        ruling("2025-10-02", "Food is an artifact type. Even though it appears on some creatures, it's never a creature type.")
        ruling("2025-10-02", "Whatever you do, don't eat the delicious cards.")
    }
}
