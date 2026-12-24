package com.wingedsheep.mtg.sets.definitions.c18.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LoyalSubordinate = card("Loyal Subordinate") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Zombie"
    power = 3
    toughness = 1
    oracleText = "Menace (This creature can't be blocked except by two or more creatures.)\n" +
        "Lieutenant — At the beginning of combat on your turn, if you control your commander, each " +
        "opponent loses 3 life."

    keywords(Keyword.MENACE)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        interveningIf = Conditions.YouControl(GameObjectFilter.Permanent.commander().ownedByYou())
        effect = Effects.LoseLife(3, EffectTarget.PlayerRef(Player.EachOpponent))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "16"
        artist = "Tomasz Jedruszek"
        flavorText = "Zombies work best when they're fed appropriately, so it's prudent to let them eat on the job."
        imageUri = "https://cards.scryfall.io/normal/front/f/4/f4df5ec3-86f2-4124-92a3-4a093667c0e2.jpg?1783934339"
        ruling("2018-07-13", "The lieutenant effect happens only once each combat, even if you somehow control multiple commanders (perhaps because you have two commanders with a partner ability from the Battlebond™ set).")
        ruling("2018-07-13", "If you have multiple commanders, you need to control only one for the lieutenant effect to happen.")
        ruling("2018-07-13", "If you don’t control your commander as the lieutenant ability resolves, you won’t get its effect.")
    }
}
