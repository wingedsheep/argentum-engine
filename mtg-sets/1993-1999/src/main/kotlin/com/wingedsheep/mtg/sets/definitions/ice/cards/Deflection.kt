package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Deflection = card("Deflection") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Change the target of target spell with a single target."

    spell {
        val single = target(TargetFilter.SpellOnStack.withSingleTarget())
        effect = Effects.ChangeTarget(spell = single)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "65"
        artist = "Mike Raabe"
        flavorText = "Up and down,\nover and through,\nback around—\nthe joke's on you."
        imageUri = "https://cards.scryfall.io/normal/front/1/0/1005a00a-6a0e-44cb-abea-37e2e53125e2.jpg?1783947516"
        ruling("2009-02-01", "If a spell targets multiple things, you can’t target it with Deflection, even if all but one of those targets has become illegal.")
        ruling("2009-02-01", "If a spell targets the same player or object multiple times, you can’t target it with Deflection.")
        ruling("2004-10-04", "The target of a spell that targets another spell on the stack can be changed to any other spell on the stack, even if the new target will resolve before the spell does.")
        ruling("2004-10-04", "You can’t make a spell which is on the stack target itself.")
        ruling("2004-10-04", "You can choose to make a spell on the stack target this spell (if such a target choice would be legal had the spell been cast while this spell was on the stack). The new target for the deflected spell is not chosen until this spell resolves. This spell is still on the stack when new targets are selected for the spell.")
        ruling("2004-10-04", "Once the spell resolves, the new target is considered to be targeted by the deflected spell. This will trigger any effects which trigger on being targeted.")
        ruling("2004-10-04", "This does not check if the current target is legal. It just checks if the spell has a single target.")
        ruling("2004-10-04", "You choose the spell to target on announcement, but you pick the new target for that spell on resolution.")
        ruling("2004-10-04", "If there is no other legal target for the spell, this does not change the target.")
        ruling("2004-10-04", "This only targets the spell being changed, not the original or new target of the spell it is affecting.")
    }
}
