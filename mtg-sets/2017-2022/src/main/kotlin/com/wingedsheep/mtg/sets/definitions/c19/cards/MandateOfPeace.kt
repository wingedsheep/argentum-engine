package com.wingedsheep.mtg.sets.definitions.c19.cards

import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MandateOfPeace = card("Mandate of Peace") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Cast this spell only during combat.\n" +
        "Your opponents can't cast spells this turn.\n" +
        "End the combat phase. (Remove all attackers and blockers from combat. Exile all spells and " +
        "abilities from the stack, including this spell.)"

    spell {
        castOnlyDuring(Phase.COMBAT)
        effect = Effects.CantCastSpells(EffectTarget.PlayerRef(Player.EachOpponent)) then Effects.EndCombatPhase
        selfExile()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "4"
        artist = "Chris Rallis"
        imageUri = "https://cards.scryfall.io/normal/front/d/2/d243055f-892e-4042-9694-13d5e99e3550.jpg?1783932814"
        ruling("2019-08-23", "Your opponents can still activate abilities, including abilities of cards in their hand (such as cycling abilities), and can still play lands.")
        ruling("2019-08-23", "Mandate of Peace doesn’t stop any player from casting spells in response to Mandate of Peace before it resolves.")
        ruling("2019-08-23", "Though other spells and abilities that are exiled won’t get a chance to resolve, they don’t count as being countered.")
        ruling("2019-08-23", "Ending the combat phase this way means the following things happen in order: 1) All spells and abilities on the stack are exiled. This includes spells and abilities that can’t be countered. 2) State-based actions are checked. No player gets priority, and no triggered abilities are put onto the stack. 3) The current phase and step ends. The game skips straight to the postcombat main phase. As this happens, all attacking and blocking creatures are removed from combat and effects that last “until end of combat” expire.")
        ruling("2019-08-23", "Any “at end of combat” triggered abilities won’t get the chance to trigger that combat because the end of combat step is skipped.")
        ruling("2019-08-23", "If any triggered abilities trigger during this process, they’re put onto the stack after the game skips to the appropriate phase or step.")
        ruling("2019-08-23", "In the rare case that the postcombat main phase is skipped, the game skips to the end step of the ending phase. If that step is also skipped, the game skips straight to the turn’s cleanup step. The cleanup step can’t be skipped.")
        ruling("2019-08-23", "If an effect allows or instructs you to cast Mandate of Peace outside of a combat phase, you can’t do so. Its restriction takes precedence over that permission. Similarly, once Mandate of Peace has resolved, your opponents can’t cast spells even if another effect allows or instructs one of them to cast a spell.")
    }
}
