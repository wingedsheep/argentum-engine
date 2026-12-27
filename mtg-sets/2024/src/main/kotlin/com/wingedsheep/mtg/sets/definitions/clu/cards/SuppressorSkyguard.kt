package com.wingedsheep.mtg.sets.definitions.clu.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SuppressorSkyguard = card("Suppressor Skyguard") {
    manaCost = "{2}{W}{U}"
    colorIdentity = "UW"
    typeLine = "Creature — Human Knight"
    power = 2
    toughness = 4
    oracleText = "Flying\n" +
        "Whenever a player attacks you, if that player has another opponent who isn't being attacked, prevent all combat damage that would be dealt to you this combat."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.you.isAttacked()
        interveningIf = Conditions.CompareAmounts(
            DynamicAmounts.countPlayersWith(
                Player.EachOtherPlayer,
                Conditions.All(
                    Conditions.PlayerIsOpponentOf(Player.You, Player.ActivePlayer),
                    Conditions.CompareAmounts(
                        DynamicAmounts.battlefield(
                            Player.Each,
                            GameObjectFilter.Creature.attackingPlayer(EffectTarget.Controller)
                        ).count(),
                        ComparisonOperator.EQ, 0
                    )
                )
            ),
            ComparisonOperator.GT, 0
        )
        effect = Effects.PreventDamage(combatOnly = true, duration = Duration.EndOfCombat)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "46"
        artist = "Valera Lutfullina"
        flavorText = "\"Attention, brawlers! You are in violation of Senate statute 2309.76-22. Halt your melee before you incur further charges.\""
        imageUri = "https://cards.scryfall.io/normal/front/f/b/fbdaca43-a5be-43e3-8dd9-3a5f2cd8f0d0.jpg?1783912571"
        ruling("2024-02-02", "If the \"intervening if\" clause of Suppressor Skyguard's last ability is no longer met when the ability tries to resolve, it won't resolve and none of its effects will happen. For example, if all of the attacking player's other opponents leave the game before Suppressor Skyguard's last ability resolves, the condition will no longer be true when the ability tries to resolve, the ability won't resolve, and damage won't be prevented.")
        ruling("2024-02-02", "Suppressor Skyguard's ability will trigger if any of the attacking player's opponents besides you aren't being attacked. It doesn't matter if that player is also attacking any planeswalkers those opponents control or battles they protect.")
    }
}
