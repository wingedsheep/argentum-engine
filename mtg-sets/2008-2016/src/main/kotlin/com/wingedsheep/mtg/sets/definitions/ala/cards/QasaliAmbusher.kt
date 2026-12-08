package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SelfAlternativeCost
import com.wingedsheep.sdk.scripting.predicates.StatePredicate
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Qasali Ambusher
 * {1}{G}{W}
 * Creature — Cat Warrior
 * 2/3
 * Reach
 * If a creature is attacking you and you control a Forest and a Plains, you may cast this creature
 * without paying its mana cost and as though it had flash.
 *
 * The flash rides on the free cast alone; a creature attacking only your planeswalkers doesn't count
 * (rulings). Forest and Plains are land subtypes, so one dual land can satisfy both.
 */
val QasaliAmbusher = card("Qasali Ambusher") {
    manaCost = "{1}{G}{W}"
    colorIdentity = "GW"
    typeLine = "Creature — Cat Warrior"
    power = 2
    toughness = 3
    oracleText = "Reach\n" +
        "If a creature is attacking you and you control a Forest and a Plains, you may cast this creature " +
        "without paying its mana cost and as though it had flash."

    keywords(Keyword.REACH)

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.ZERO,
        condition = Conditions.All(
            Conditions.AnyPlayerControls(
                GameObjectFilter.Creature.withStatePredicate(StatePredicate.IsAttackingPlayer(EffectTarget.Controller))
            ),
            Conditions.YouControl(GameObjectFilter.Land.withSubtype("Forest")),
            Conditions.YouControl(GameObjectFilter.Land.withSubtype("Plains")),
        ),
        asThoughFlash = true,
    )

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "184"
        artist = "Kev Walker"
        flavorText = "The surprise of a battle cry can be as deadly as a blade."
        imageUri = "https://cards.scryfall.io/normal/front/b/e/be4e1284-eea2-4fc4-99e4-ed53176939ba.jpg?1783942541"
    }
}
