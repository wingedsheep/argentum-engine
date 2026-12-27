package com.wingedsheep.mtg.sets.definitions.cn2.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GarrulousSycophant = card("Garrulous Sycophant") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Advisor"
    power = 1
    toughness = 4
    oracleText = "At the beginning of your end step, if you're the monarch, each opponent loses 1 life and you gain 1 life."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        interveningIf = Conditions.YouAreTheMonarch
        effect = Effects.LoseLife(1, EffectTarget.PlayerRef(Player.EachOpponent)) then Effects.GainLife(1)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "43"
        artist = "Lake Hurwitz"
        flavorText = "\"Marchesa's poison is delivered by more than daggers.\"\n—Adriana, Captain of the Guard"
        imageUri = "https://cards.scryfall.io/normal/front/7/e/7e38aafe-d89f-412d-b7b5-1060bff51c6e.jpg?1783937352"
        ruling("2016-08-23", "The last ability of Garrulous Sycophant checks to see if you're the monarch as your end step begins. If you're not, the ability won't trigger at all. You won't be able to do anything that would make you the monarch during your end step in time to have that ability trigger. The ability will also check to see if you're the monarch as it tries to resolve. If you're not the monarch at that time, the ability will have no effect.")
        ruling("2016-08-23", "Being the monarch carries two inherent triggered abilities. \"At the beginning of the monarch's end step, that player draws a card\" and \"Whenever a creature deals combat damage to the monarch, its controller becomes the monarch.\"")
        ruling("2016-08-23", "Abilities that trigger whenever you \"become the monarch\" trigger only if you aren't already the monarch. For example, if you are already the monarch as Custodi Lich enters the battlefield, its last ability won't trigger.")
        ruling("2016-08-23", "The game starts with no monarch. Once an effect makes one player the monarch, the game will have exactly one monarch from that point forward.")
        ruling("2016-08-23", "If the triggered ability that causes the monarch to draw a card goes on the stack, and a different player becomes the monarch before that ability resolves, the first player will still draw the card.")
    }
}
