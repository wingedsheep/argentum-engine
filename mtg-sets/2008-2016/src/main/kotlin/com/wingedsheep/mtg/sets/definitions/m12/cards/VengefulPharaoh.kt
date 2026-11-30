package com.wingedsheep.mtg.sets.definitions.m12.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Vengeful Pharaoh
 * {2}{B}{B}{B}
 * Creature — Zombie
 * 5/4
 * Deathtouch
 * Whenever combat damage is dealt to you or a planeswalker you control, if this card is in your
 * graveyard, destroy target attacking creature, then put this card on top of your library.
 *
 * The trigger functions only from the graveyard ([Zone.GRAVEYARD] trigger zone) and batches per
 * recipient: once for you however many creatures hit you, plus once for each planeswalker you
 * control that was dealt combat damage (`orPlaneswalkersYouControl`). A Pharaoh killed by the same
 * combat damage wasn't in the graveyard when it was dealt, so it doesn't trigger. The intervening
 * "if" is re-checked on resolution: once the first trigger has put it on top of the library, a
 * second one does nothing. (`SourceInZone` reads zone membership by entity id, so a Pharaoh that
 * left and came back to the graveyard before the second trigger resolves isn't told apart from the
 * one that triggered — an engine-wide object-identity limit shared by every graveyard trigger.)
 */
val VengefulPharaoh = card("Vengeful Pharaoh") {
    manaCost = "{2}{B}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Zombie"
    oracleText = "Deathtouch (Any amount of damage this deals to a creature is enough to destroy it.)\n" +
        "Whenever combat damage is dealt to you or a planeswalker you control, if this card is in " +
        "your graveyard, destroy target attacking creature, then put this card on top of your library."
    power = 5
    toughness = 4

    keywords(Keyword.DEATHTOUCH)

    triggeredAbility {
        trigger = Triggers.oneOrMore(GameObjectFilter.Creature).dealCombatDamageToYou(orPlaneswalkersYouControl = true)
        triggerZone = Zone.GRAVEYARD
        interveningIf = Conditions.SourceInZone(Zone.GRAVEYARD)
        val attacker = target(TargetFilter.AttackingCreature)
        effect = Effects.Destroy(attacker) then Effects.PutOnTopOfLibrary(EffectTarget.Self)
        description = "Whenever combat damage is dealt to you or a planeswalker you control, if this card " +
            "is in your graveyard, destroy target attacking creature, then put this card on top of your library."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "116"
        artist = "Igor Kieryluk"
        imageUri = "https://cards.scryfall.io/normal/front/1/2/12e0ca97-bc57-4084-86b4-e2e06152cb1c.jpg?1783941076"
    }
}
