package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.DamageType
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SoltariGuerrillas = card("Soltari Guerrillas") {
    manaCost = "{2}{R}{W}"
    colorIdentity = "WR"
    typeLine = "Creature — Soltari Soldier"
    power = 3
    toughness = 2
    oracleText = "Shadow (This creature can block or be blocked by only creatures with shadow.)\n" +
        "{0}: The next time this creature would deal combat damage to an opponent this turn, it deals that " +
        "damage to target creature instead."

    keywords(Keyword.SHADOW)

    activatedAbility {
        cost = Costs.Mana("{0}")
        val t = target(TargetFilter.Creature)
        effect = Effects.RedirectNextDamage(
            protectedTargets = listOf(EffectTarget.PlayerRef(Player.EachOpponent)),
            redirectTo = t,
            fromSource = EffectTarget.Self,
            damageType = DamageType.Combat
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "272"
        artist = "Val Mayerik"
        imageUri = "https://cards.scryfall.io/normal/front/1/b/1b683571-6ac5-4d65-99a6-981755ed4764.jpg?1783946609"
        ruling("2021-03-19", "Once a creature has been blocked, that creature remains blocked and will deal and be dealt combat damage even if it gains or loses shadow or if the blocking creature gains or loses shadow.")
        ruling("2021-03-19", "If an attacking creature has multiple evasion abilities, such as shadow and flying, a creature can block it only if that creature satisfies all of the appropriate evasion abilities.")
        ruling("2021-03-19", "Multiple instances of shadow on the same creature are redundant.")
        ruling("2008-08-01", "Regardless of when the ability is activated, it will apply to the defending player at the time Soltari Guerrillas tries to deal combat damage to them.")
    }
}
