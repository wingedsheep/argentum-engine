package com.wingedsheep.mtg.sets.definitions.isd.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersAsCopy
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CopyExceptions
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Evil Twin — {2}{U}{B} Creature — Shapeshifter 0/0.
 *
 * The destroy ability rides [CopyExceptions.addedActivatedAbilities], so it is a copiable value (a
 * Clone of Evil Twin has it too). "The same name as this creature" is `SharesNameWith(Self)`, read
 * from projected state at targeting and resolution — the copied creature's name, not "Evil Twin".
 */
val EvilTwin = card("Evil Twin") {
    manaCost = "{2}{U}{B}"
    colorIdentity = "UB"
    typeLine = "Creature — Shapeshifter"
    power = 0
    toughness = 0
    oracleText = "You may have this creature enter as a copy of any creature on the battlefield, except it has \"{U}{B}, {T}: Destroy target creature with the same name as this creature.\""

    replacementEffect(EntersAsCopy(
        exceptions = CopyExceptions(addedActivatedAbilities = listOf(
            grantedActivatedAbility {
                cost = Costs.Composite(Costs.Mana("{U}{B}"), Costs.Tap)
                val t = target(TargetFilter(GameObjectFilter.Creature.sharingNameWith(EffectTarget.Self)))
                effect = Effects.Destroy(t)
            }
        ))
    ))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "212"
        artist = "Greg Staples"
        flavorText = "You can always tell the evil one by the dagger he's sticking in you."
        imageUri = "https://cards.scryfall.io/normal/front/3/a/3a53487a-c00b-42da-904c-f022a0c5b1ed.jpg?1783940907"
        ruling("2017-03-14", "The activated ability that Evil Twin gains as part of its copy effect is a copiable value that other effects may copy.")
        ruling("2017-03-14", "If the chosen creature has {X} in its mana cost, X is considered to be 0.")
        ruling("2017-03-14", "If the chosen creature is copying something else (for example, if the chosen creature is another Evil Twin), then your Evil Twin enters the battlefield as whatever the chosen creature copied.")
        ruling("2017-03-14", "Evil Twin copies exactly what was printed on the original creature (unless that creature is copying something else or is a token; see below) and it gains the activated ability. It doesn't copy whether that creature is tapped or untapped, whether it has any counters on it or any Auras and Equipment attached to it, or any non-copy effects that have changed its power, toughness, types, color, or so on.")
        ruling("2017-03-14", "Any enters-the-battlefield abilities of the copied creature will trigger when Evil Twin enters the battlefield. Any \"as [this creature] enters the battlefield\" or \"[this creature] enters the battlefield with\" abilities of the chosen creature will also work.")
        ruling("2017-03-14", "If Evil Twin somehow enters the battlefield at the same time as another creature, Evil Twin can't become a copy of that creature. You may choose only a creature that's already on the battlefield.")
        ruling("2017-03-14", "You can choose not to copy anything. In that case, Evil Twin enters the battlefield as a 0/0 creature, and is probably put into the graveyard immediately.")
        ruling("2017-03-14", "If the chosen creature is a token, Evil Twin copies the original characteristics of that token as stated by the effect that created the token. Evil Twin is not a token in this case.")
    }
}
