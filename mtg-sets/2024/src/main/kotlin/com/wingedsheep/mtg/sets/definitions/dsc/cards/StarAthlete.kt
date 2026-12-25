package com.wingedsheep.mtg.sets.definitions.dsc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val StarAthlete = card("Star Athlete") {
    manaCost = "{1}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Warrior"
    power = 3
    toughness = 2
    oracleText = "Menace\n" +
        "Whenever this creature attacks, choose up to one target nonland permanent. Its controller may " +
        "sacrifice it. If they don't, this creature deals 5 damage to that player.\n" +
        "Blitz {3}{R} (If you cast this spell for its blitz cost, it gains haste and \"When this creature " +
        "dies, draw a card.\" Sacrifice it at the beginning of the next end step.)"

    keywords(Keyword.MENACE)

    keywordAbility(KeywordAbility.blitz("{3}{R}"))

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val t = target(TargetFilter.NonlandPermanent, optional = true)
        effect = Effects.If(
            Conditions.TargetMatchesFilter(GameObjectFilter.NonlandPermanent, t),
            Effects.May(
                Effects.SacrificeTarget(t, sacrificedByItsController = true),
                otherwise = Effects.DealDamage(5, EffectTarget.TargetController),
                decisionMaker = EffectTarget.TargetController,
                prompt = "Sacrifice the permanent to avoid 5 damage?"
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "29"
        artist = "Andrey Kuzinskiy"
        imageUri = "https://cards.scryfall.io/normal/front/5/c/5c7c23a6-53ff-4588-838c-7936cb9eb86b.jpg?1783909656"
        ruling("2024-09-20", "If you pay the blitz cost to cast a creature spell, that permanent will be sacrificed only if it's still on the battlefield when that triggered ability resolves. If it dies or goes to another zone before then, it will stay where it is.")
        ruling("2024-09-20", "If a creature enters as a copy of or becomes a copy of a creature whose blitz cost was paid, the copy won't have haste, won't be sacrificed, and its controller won't draw a card when it dies.")
        ruling("2024-09-20", "If you choose to pay the blitz cost rather than the mana cost, you're still casting the spell. It goes on the stack and can be responded to and countered. You can cast a creature spell for its blitz cost only if you could cast that creature spell. Most of the time, this means during your main phase when the stack is empty.")
        ruling("2024-09-20", "If the creature was cast using its blitz ability, the triggered ability that lets its controller draw a card triggers when it dies for any reason, not just when you sacrifice it during the end step.")
        ruling("2024-09-20", "If the target permanent is an illegal target as Star Athlete's second ability tries to resolve, it won't resolve and none of its effects will happen. No player will be dealt damage, and no permanents will be sacked . . . er, sacrificed.")
        ruling("2024-09-20", "You don't have to attack with the creature with blitz unless another ability says you do.")
    }
}
