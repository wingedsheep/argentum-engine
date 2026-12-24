package com.wingedsheep.mtg.sets.definitions.c18.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.divRoundedUp
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SkullStorm = card("Skull Storm") {
    manaCost = "{7}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "When you cast this spell, copy it for each time you've cast your commander from the command zone " +
        "this game.\n" +
        "Each opponent sacrifices a creature of their choice. Each opponent who can't loses half their " +
        "life, rounded up."

    triggeredAbility {
        trigger = Triggers.self.isCast()
        effect = Effects.CopyTargetSpell(
            target = EffectTarget.TriggeringEntity,
            copies = DynamicAmounts.commanderCastCount(),
            mayChooseNewTargets = false,
        )
    }

    spell {
        effect = Effects.Sacrifice(GameObjectFilter.Creature, target = EffectTarget.PlayerRef(Player.EachOpponent)) then
            Effects.ForEachPlayer(
                Player.EachOpponent,
                Effects.If(
                    Conditions.Not(Conditions.YouSacrificedThisWay),
                    Effects.LoseLife(DynamicAmounts.lifeTotal(Player.You) divRoundedUp 2, EffectTarget.Controller),
                ),
            )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "18"
        artist = "Mark Poole"
        flavorText = "A rapid and catastrophic decline."
        imageUri = "https://cards.scryfall.io/normal/front/0/5/05e95b4c-1b59-4eec-8392-794b35202aad.jpg?1783934338"
        ruling("2018-07-13", "The copies are created on the stack, so they’re not “cast.” Abilities that trigger when a player casts a spell (such as the Storm’s ability itself) won’t trigger.")
        ruling("2018-07-13", "Each Storm’s triggered ability counts only how many times you’ve cast your commander from the command zone before that triggered ability resolves. If you cast your commander again later, you won’t get another copy.")
        ruling("2018-07-13", "The amount of life to lose is determined only as Skull Storm resolves. For example, if an opponent controls no creatures and has 30 life when you cast Skull Storm and make two copies, the first to resolve causes that opponent to lose 15 life (so they have 15 life left), the second causes that opponent to lose 8 life (7 life left), and the original spell causes that player to lose 4 life, leaving the player at 3 life.")
        ruling("2018-07-13", "Each Storm’s triggered ability can copy the Storm spell even if that spell is countered before that ability resolves.")
        ruling("2018-07-13", "If your commander was countered, that time you cast it still counts.")
        ruling("2018-10-05", "If you have multiple commanders, you’ll copy this spell for each time you’ve cast either of them. For example, if you’ve cast one commander once and one twice, you’ll copy this spell three times.")
    }
}
