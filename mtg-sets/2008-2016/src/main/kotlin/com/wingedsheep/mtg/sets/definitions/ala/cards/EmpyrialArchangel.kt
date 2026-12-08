package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.RedirectDamage
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Empyrial Archangel — Shards of Alara #166 (canonical printing)
 * {4}{G}{W}{W}{U} · Creature — Angel · 5/8
 *
 * Flying
 * Shroud
 * All damage that would be dealt to you is dealt to this creature instead.
 *
 * The Palisade Giant shape, controller half only: a static [RedirectDamage] to
 * [EffectTarget.Self] for damage to the controller ([Recipient.You]). Redirection keeps the
 * damage's combat status, so combat damage aimed at you lands on the Archangel as combat damage.
 */
val EmpyrialArchangel = card("Empyrial Archangel") {
    manaCost = "{4}{G}{W}{W}{U}"
    colorIdentity = "GWU"
    typeLine = "Creature — Angel"
    oracleText = "Flying\n" +
        "Shroud (This creature can't be the target of spells or abilities.)\n" +
        "All damage that would be dealt to you is dealt to this creature instead."
    power = 5
    toughness = 8

    keywords(Keyword.FLYING, Keyword.SHROUD)

    replacementEffect(
        RedirectDamage(
            redirectTo = EffectTarget.Self,
            appliesTo = EventPattern.DamageEvent(recipient = Recipient.You),
        )
    )

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "166"
        artist = "Greg Staples"
        flavorText = "Her wings are the prayers of the devoted; her sword, the despair of the vile."
        imageUri = "https://cards.scryfall.io/normal/front/4/3/43b789ea-df50-49a5-bd64-3b74b4042f83.jpg?1783942546"
    }
}
