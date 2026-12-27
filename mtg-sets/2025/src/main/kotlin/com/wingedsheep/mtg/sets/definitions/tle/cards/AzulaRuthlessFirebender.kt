package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.firebending
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AzulaRuthlessFirebender = card("Azula, Ruthless Firebender") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Human Noble"
    power = 3
    toughness = 3
    oracleText = "Firebending 1 (Whenever this creature attacks, add {R}. This mana lasts until end of combat.)\n" +
        "Whenever Azula attacks, you may discard a card. Then you get an experience counter for each player " +
        "who discarded a card this turn.\n" +
        "{2}{B}: Until end of turn, Azula gets +1/+1 for each experience counter you have and gains menace."

    firebending(1)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val discarded = DynamicAmounts.countPlayersWith(
            Player.Each,
            Conditions.CompareAmounts(DynamicAmounts.cardsDiscardedThisTurn(Player.You), ComparisonOperator.GT, 0)
        )
        effect = Effects.May(Effects.Discard(1)) then
            Effects.AddDynamicCounters(CounterType.EXPERIENCE, discarded, EffectTarget.Controller)
    }

    activatedAbility {
        cost = Costs.Mana("{2}{B}")
        effect = Effects.ModifyStats(DynamicAmounts.playerCounterCount(CounterType.EXPERIENCE), DynamicAmounts.playerCounterCount(CounterType.EXPERIENCE), EffectTarget.Self) then
            Effects.GrantKeyword(Keyword.MENACE, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "101"
        artist = "Rose Benjamin"
        imageUri = "https://cards.scryfall.io/normal/front/c/1/c1aab711-c113-458c-848e-9369c0149d61.jpg?1783904827"
        ruling("2025-10-02", "\"Firebending N\" is a keyword that represents the ability \"Whenever this creature attacks, add N {R}. Until end of combat, you don't lose this mana as steps end.\"")
        ruling("2025-10-02", "The experience counter goes on you, the player, not on Azula. You will keep that counter even if Azula, Ruthless Firebender dies.")
        ruling("2025-10-02", "All experience counters are identical, no matter how you got them. For example, the last ability will count experience counters that you got from the second ability, from another ability, from another copy of Azula, Ruthless Firebender, and so on.")
        ruling("2025-10-02", "Mana from firebending abilities isn't lost until you leave combat and go to your second main phase. It can be used at any time during combat, even after combat damage has been dealt.")
        ruling("2025-10-02", "Any other mana you add during combat will still be lost as normal when moving between steps of combat.")
        ruling("2025-10-02", "Firebending abilities aren't mana abilities. They use the stack and can be responded to.")
        ruling("2025-10-02", "Multiple instances of firebending on the same creature trigger separately, each granting you the appropriate amount of mana.")
    }
}
