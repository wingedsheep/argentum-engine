package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.advisor.CardAdvisorModule
import com.wingedsheep.ai.engine.advisor.modules.BloomburrowAdvisorModule
import com.wingedsheep.ai.engine.advisor.modules.OnslaughtAdvisorModule
import com.wingedsheep.ai.engine.budget.BudgetPolicy
import com.wingedsheep.ai.engine.budget.LegacyBudgetPolicy
import com.wingedsheep.ai.engine.budget.TieredBudgetPolicy
import com.wingedsheep.ai.engine.evaluation.CreatureValuation
import com.wingedsheep.ai.engine.evaluation.EvalWeights
import com.wingedsheep.ai.engine.rollout.RolloutSettings

/**
 * A named, reproducible configuration of the engine AI.
 *
 * This is the versioning seam the arena measures against, and the switchboard the later phases of
 * `backlog/engine-ai-improvement.md` hang their features off (candidate evaluator, rollout counts,
 * determinizations, budget overrides). Today it carries only what is actually wired — a profile
 * field that nothing reads would be a lie about what a run measured.
 *
 * **[LEGACY_V0] is the permanent reference opponent.** Every later version reports its win rate
 * against it, so the numbers stay comparable across months. It must never be "improved"; if a
 * refactor moves it, `FrozenBaselineTest` fails, which is the whole point of that test.
 */
data class AiProfile(
    /** Stable identifier. Appears in arena reports and CSV rows; treat it as part of the API. */
    val id: String,
    /**
     * Per-set card advisor modules. Modules and the advisors they register are stateless
     * singletons, so one profile instance is safe to share across threads and games.
     */
    val advisorModules: List<CardAdvisorModule> = emptyList(),
    /** Resource-backed leaf-evaluation vector. Unknown ids use the compiled default safely. */
    val evalWeightsId: String = EvalWeights.DEFAULT_ID,
    /**
     * Phase 4a: only propose actions the AI can actually take, and skip windows where it has
     * none.
     *
     * Routes candidate generation and whole-window skipping through
     * [com.wingedsheep.engine.legalactions.MeaningfulActionFilter] — the same rules the client's
     * auto-pass uses — and fixes the Strategist's target filling to fill the slots it can instead
     * of abandoning a spell whose *optional* slot happens to be empty. Off for [LEGACY_V0]:
     * the second half is a plain bug fix, but the reference opponent has to stay frozen or every
     * number published against it silently rebases.
     */
    val useMeaningfulFilter: Boolean = false,
    /**
     * Phase 4b. How much search one decision may spend. [LegacyBudgetPolicy] is today's
     * constants with no global deadline.
     */
    val budgetPolicy: BudgetPolicy = LegacyBudgetPolicy,
    /**
     * Phase 6: structural card knowledge
     * ([com.wingedsheep.ai.engine.knowledge.CardIntent]).
     *
     * Turns on three consumers at once — `BoardPresence.permanentValue`'s flat `0.5` for every
     * non-creature permanent, `Strategist.heuristicTargetRank`'s flat `0.0` for one, and the
     * intent-driven [com.wingedsheep.ai.engine.knowledge.HoldPolicy] that replaces the hardcoded
     * end-step discount. Off for [LEGACY_V0]: the reference opponent has to stay frozen or every
     * number published against it silently rebases.
     */
    val useCardIntent: Boolean = false,
    /**
     * Phase 7: score a candidate by the mean of several short playouts instead of one static
     * evaluation. Null is the off position and leaves the greedy 1-ply leaf in place.
     *
     * This is the plan's primary strength lever, and the only phase so far whose job is to move a
     * win rate rather than enable one. Off for [LEGACY_V0] for the usual reason — the reference
     * opponent has to stay frozen — and off for [CURRENT] until the arena says it should ship.
     *
     * How *many* playouts a decision gets comes from the budget tier, not from here; see
     * [com.wingedsheep.ai.engine.budget.SearchAllowances.rolloutPlayouts]. A profile with rollouts
     * on and [LegacyBudgetPolicy] still gets them, at the nominal NORMAL count — which is what
     * makes `v0-rollout` an attributable one-variable change from `v0`.
     */
    val rollouts: RolloutSettings? = null,
    /**
     * Phase 8: sample opponent hand identities and library order before rollout evaluation.
     * Off preserves the historical full-information agents used as arena controls.
     */
    val determinizeHiddenInformation: Boolean = false,
    /**
     * Carry a candidate simulation through the combat damage step once blockers are declared,
     * instead of stopping at the empty stack that sits one step before it.
     *
     * The cheap half of what Phase 7's rollouts were bought for. Three of the suite's six
     * remaining failures pay mana now for a payoff that only lands at damage — a Fog, a
     * regeneration shield, a firebreathing pump — and a one-ply evaluator that stops at the empty
     * stack sees only the cost. Unlike a rollout this adds no sampling and no horizon *beyond*
     * combat, so it cannot manufacture the tempo blindness that made `v0-rollout` lose
     * `respond-02`.
     *
     * See [GameSimulator]'s constructor for why it starts at declare-blockers rather than
     * declare-attackers.
     */
    val resolveThroughCombatDamage: Boolean = false,
    /**
     * Charge an attack plan's estimated crack-back as the life it would actually cost, rather
     * than a flat −3.0 that only fires when the crack-back is exactly lethal.
     *
     * See [CombatAdvisor]'s constructor. The target is `race-03` — "keep the ground creature home
     * to block the 3/3" — which is the one attack-vs-hold position the evaluator owns rather than
     * `CombatSeed`, and which the rollouts do not close either.
     */
    val priceCrackBackAsLife: Boolean = false,
    /**
     * With [priceCrackBackAsLife], charge the life a crack-back would cost *without* chump blocks,
     * keeping chump blocks only for deciding whether the crack-back is lethal. See [CombatAdvisor]'s
     * constructor. Without it the life-priced crack-back holds a 2/2 home to chump a tapped 3/3
     * rather than attack past it — `race-06`, which [priceCrackBackAsLife] alone breaks.
     */
    val crackBackWithoutChumps: Boolean = false,
    /**
     * Stop charging a land drop as card loss. A land moving from hand to battlefield is not a card
     * spent, it is a card converted to mana — and mana is what [EvaluationWeights.tempo] and
     * `BoardPresence` already price.
     *
     * See [com.wingedsheep.ai.engine.evaluation.CardAdvantage]'s `heldCardCount`. The target is
     * `sequencing-02` — "on the last card in hand, still make the land drop" — the one puzzle every
     * profile measured so far fails, `production` and `production-candidate-tuned` included. It is
     * also the one whose real-game frequency is highest: any turn whose only card in hand is a land
     * is a turn the AI skips its land drop, and every game reaches several.
     *
     * Not the same lever as [EvaluationWeights.topdeckPenalty], which the promotion run reached for
     * and rejected. Moving the constant to −1.0 also closes this puzzle, but by making an empty hand
     * cheaper *everywhere* — which is why it cost `respond-02`. This changes what a hand *contains*
     * and leaves the cliff exactly where it is.
     */
    val landDropIsNotCardLoss: Boolean = false,
    /**
     * Judge a land drop by the mana it makes *usable*, not by whether the land arrives untapped.
     *
     * `BoardPresence` prices an untapped land 0.6 and a tapped one 0.3, flat — the only thing in the
     * evaluator that tells one land drop from another. It is the right ranking for the wrong reason,
     * and the reason matters on any turn where the extra mana is dead: with a 4-drop in hand and
     * three lands out, the tapland is *free* now and the basic is what you want untapped next turn,
     * so the constant plays the sequence exactly backwards and the 4-drop slips a turn.
     *
     * See [com.wingedsheep.ai.engine.evaluation.BoardPresence]'s `landSequencing`, which refunds the
     * charge when nothing in hand could have spent the mana and prices a tapland still *in* hand as
     * the deferred cost it is. Needs [useCardIntent]: "always enters tapped" is card knowledge, read
     * off [com.wingedsheep.ai.engine.knowledge.CardIntent.entersTapped].
     *
     * The targets are `sequencing-07` / `sequencing-08` — the same board, the same two lands, and
     * opposite right answers depending only on what the hand wants to cast. The flat constant can
     * solve one or the other, never both.
     */
    val sequenceLandsByUsableMana: Boolean = false,
    /**
     * A combat trick's window is the one where blocks are already in — not any step of combat.
     *
     * [com.wingedsheep.ai.engine.knowledge.HoldPolicy] pays a trick its combat bonus in every
     * combat step, `BEGIN_COMBAT` and `DECLARE_ATTACKERS` included. Both are *before* blocks, and
     * spending a trick there is worse than spending it late for a reason no board evaluation can
     * see: it hands the defender the information. The 2/2 that would have gone unblocked gets
     * chump-blocked once it is visibly a 5/5, and the pump that was exactly lethal buys nothing.
     *
     * The targets are `instants-07` / `instants-08` — the same board and the same trick one step
     * apart, cast it after no blocks, hold it before them. Needs [useCardIntent], which is what
     * `HoldPolicy` runs on at all.
     *
     * Pairs with [com.wingedsheep.ai.engine.budget.TieredBudgetPolicy.preDamageCombatIsNormal],
     * and the pair is not separable in either direction: this one alone teaches the AI to wait for
     * a window it then cannot spend, and that one alone teaches it to convert in a window it
     * should not have reached.
     */
    val combatTricksWaitForBlocks: Boolean = false,
    /**
     * Score the race in **urgency** — the share of a life total removed per turn — rather than in
     * turns, so a distant clock is discounted and an absent one is simply zero.
     *
     * [com.wingedsheep.ai.engine.evaluation.ThreatAssessment] measures the race by subtracting one
     * side's turns-to-kill from the other's, and hands a side with no attacker the sentinel `99.0`.
     * The sentinel goes into the subtraction: an empty board facing a lone 2/2 scores
     * `(99 − 10) × 1.5`, or −160 once weighted, on a scale where that same 2/2 is worth 3.6 of board
     * presence and a point of life is worth 1. It fires in both directions — a 5/5 against no
     * creatures reads **+190** — so every position with an empty board on one side is decided by
     * this one term.
     *
     * The sentinel is the symptom; measuring the race in raw turns is the cause. A turn is not a
     * turn: the gap between dying on turn 10 and turn 20 counted for as much as the gap between
     * dying next turn and the turn after, and a great deal happens in ten turns. Urgency is `1 /
     * turns`, so it discounts distance the way distance should be discounted, needs no sentinel, and
     * is linear in power — which turns got backwards, pricing 2 power → 4 at twice what it priced
     * 4 → 8. See [com.wingedsheep.ai.engine.evaluation.ThreatAssessment.RACE_URGENCY_SCALE] for the
     * scale sweep, and [PRODUCTION_RACECLOCK] for what it moves.
     *
     * The target is `lastchance-05` — Unsummon our own Serra Angel in response to a Murder, rather
     * than bouncing the opposing 2/2. Saving the Angel leaves their 2/2 on board and so pays the
     * −160; throwing it away clears the board and does not. Nothing about the *card* was misread,
     * and `PuzzleSuiteTest` was right to record the miss as target polarity: this is where the
     * polarity comes from.
     */
    val discountedRaceClock: Boolean = false,
    /**
     * Charge a removal spell for pointing at a creature that isn't worth a card yet — so the AI
     * stops spending its Pacifism on the first 1/1 across the table.
     *
     * A one-ply evaluator scores the board right after the removal resolves, sees an opposing
     * creature gone, and has no term at all for the option the card *was*. So the removal fires at
     * the first legal target, every game, whatever it is.
     *
     * Phase 6 built the obvious fix — a **constant** penalty on "instant removal in our own main
     * phase" — measured it, and removed it: the one large enough to change behaviour also vetoed
     * casting a Disenchant at the only artifact on the table. See
     * [com.wingedsheep.ai.engine.knowledge.HoldPolicy]'s KDoc for the verdict.
     *
     * [com.wingedsheep.ai.engine.knowledge.RemovalPatience] charges a different thing. Not the
     * window — the **target**, by how far its board value falls short of a creature the removal's
     * own mana value should expect to trade with, priced at the profile's `boardPresence` weight.
     * A 1/1 under a Murder is 2.8 points short and pays; a 3/3 is fair and pays nothing; a
     * Disenchant is not aimed at a creature at all and is out of scope by construction, which is
     * what makes this a proportional comparison rather than the preference a constant could not
     * price. It ends four ways: a **hard veto** on any turn where the opponent has lethal on board
     * (`ThreatAssessment.lethalOnBoardAgainst`, the same predicate the evaluator's own −10.0 term
     * uses — the AI must never sit on removal while it dies, and a magnitude argument is not a
     * guarantee); a hand at the discard limit; a bar that decays to nothing by turn 14; and, short
     * of lethal, a board score that outvotes it whenever the kill is genuinely urgent.
     *
     * The targets are `timing-01` — hold the Murder against a lone 2/2 with five open lands across
     * the table, the puzzle `KNOWN_FAILURES` records as "the exact case `HoldPolicy` declines on
     * purpose" — and the new `removal-07` / `removal-08` pair, which holds the board fixed and
     * moves only the hand size. Needs [useCardIntent], which is what the policy runs on at all.
     *
     * Note that `timing-01` can only move on a profile that *also* has [discountedRaceClock]: with
     * the turns-form sentinel in play, killing the opponent's only creature scores about +160, and
     * no defensible discount competes with that. [PRODUCTION_PATIENCE]'s attribution column is
     * therefore expected to be quiet there, and [PRODUCTION_CANDIDATE_PATIENCE]'s is not.
     */
    val holdRemovalForBetterTargets: Boolean = false,
    /**
     * The same question [holdRemovalForBetterTargets] asks about a creature, asked about a spell on
     * the stack: **is this worth the counterspell?**
     *
     * The target is `respond-02` — a Counterspell spent on a Grizzly Bears while the opponent still
     * holds cards and five untapped lands. The leaf sees an opposing spell gone and has no term for
     * the option the counter *was*, so it fires at whatever it is offered. On the live agent that
     * mistake beats passing by **+1.28**, where the four counters the same category says it *should*
     * make win by 10 to 20 — small enough for a discount to fix, and far enough from the right plays
     * that nothing correct is at risk.
     *
     * [com.wingedsheep.ai.engine.knowledge.CounterPatience] sets its bar at what the caster can still
     * deploy this turn — `1.4 × their untapped lands`, the same per-mana rate the removal bar uses —
     * and charges what the countered spell falls short of it. An opponent who tapped out scores a bar
     * of zero, which is why every other counterspell position in the suite is untouched by
     * construction; an instant or a sorcery is declined outright, because its worth *is* what it does
     * to the board and the leaf already simulates that. It shares
     * [com.wingedsheep.ai.engine.knowledge.Patience]'s three releases with the removal bar, plus one
     * of its own: an opponent with an empty hand has nothing better coming.
     *
     * The countered spell is priced by what it **is** rather than what it cost, which is what makes
     * an anthem come out right in both directions: "creatures you control get +1/+1" cast into an
     * empty board is worth letting resolve, and the same card cast by a player with ten creatures
     * prices out above any bar. Needs [useCardIntent], like everything else the policy reads.
     */
    val holdCountersForBetterSpells: Boolean = false,
    /**
     * Hand an instant-speed draw spell the opponent's-end-step window
     * [com.wingedsheep.ai.engine.knowledge.HoldPolicy] already hands instant-speed removal.
     *
     * The target is `timing-05` — two Islands, an Opt, the opponent's end step, and an AI that
     * passes to cleanup with the mana unspent. `KNOWN_FAILURES` has recorded the diagnosis since
     * Phase 2c: Phase 6 correctly switched off `Strategist`'s blanket `passScore - 1.5` at that
     * window, because the same constant also paid for dumping a pump that expires in cleanup, and
     * nothing replaced the half of it that was right. `HoldPolicy` only ever hands the end step back
     * to REMOVAL, so a DRAW-tagged instant gets nothing, and a cantrip's own board value is about
     * zero — a card drawn against a card spent — so it loses to passing at every window there is.
     *
     * Its pair is `instants-06`, which asserts the *opposite* about the same step: a Giant Growth
     * cast at the opponent's end step is thrown away. That stays answered without a second rule,
     * because an expiring pump is [com.wingedsheep.ai.engine.knowledge.IntentTag.COMBAT_TRICK] and
     * the trick branch runs first — which is the whole reason this is a window on a *tag* rather
     * than a discount on a *step*. Needs [useCardIntent], like everything else the policy reads.
     */
    val cashCantripsInTheEndStep: Boolean = false,
    /**
     * Stop deploying a **flash creature on our own turn** when the ambush window is still ahead.
     *
     * The target is `instants-09`, taken from a real game: turn 7, our own precombat main, a
     * Restoration Angel in hand and four Plains untapped, and the AI jams it. The leaf sees a 3/4
     * flier on the battlefield and scores it the same wherever in the turn it landed, so casting
     * beat passing by **+4.06** — the creature's whole board value — and every reason flash was
     * printed (hold the mana, see their attack, ambush a creature) is worth exactly zero to a
     * one-ply evaluator.
     *
     * [com.wingedsheep.ai.engine.knowledge.AmbushWindow] answers it with a
     * [com.wingedsheep.ai.engine.knowledge.TimingVerdict.NoWindow] rather than a discount, and its
     * KDoc carries the argument for why this is the one window branch that can honestly do that:
     * a bonus on the *good* window — the shape the removal branch uses — cannot correct a decision
     * made three steps earlier, and unlike "hold the removal" the claim is provable. Casting a
     * no-haste flash permanent now is dominated by casting it at the next free window *unless the
     * permanent does something in between*, and that list is finite and readable off the card:
     * it attacks, its ETB changes a combat, its ETB hands us a resource to spend, or the opponent
     * has something on the stack (our own triggers and spells are not a window to respond in). Any
     * of the four and the floor declines. [LIVE] ships it.
     *
     * It inherits [com.wingedsheep.ai.engine.knowledge.Patience]'s three releases whole — lethal on
     * board, a hand at maximum size, a game past turn 14 — which is what keeps a floor this hard
     * from turning the card into a brick, and adds one of its own: once the opponent declares
     * attackers, holding longer buys nothing. Needs [useCardIntent], like everything else the
     * policy reads.
     *
     * Its negative controls are the rest of `instants` and the whole of `timing`: a flash creature
     * with haste, one whose ETB clears a blocker, and the ambush window itself, where it must
     * actually cast. A term that only ever says "don't" would score well on a suite by never
     * playing, which is why `instants-10` asserts the cast.
     */
    val holdFlashPermanentsForAmbush: Boolean = false,
    /**
     * Stop paying for an **activated ability whose whole payoff expires at cleanup** in a window
     * where nothing can spend it.
     *
     * The target is `instants-14`, taken from a real game: turn 4, the *opponent's* precombat main,
     * an Olivia's Dragoon (`Discard a card: This creature gains flying until end of turn`) that
     * entered last turn, and the AI discards a Battleground Geist to give it flying. A card, for a
     * keyword that is gone at cleanup, on a turn where the opponent controls no flier for it to
     * block and no combat it can attack in.
     *
     * The leaf scores it at **+2.35**, and both halves of that are the evaluator working as
     * designed. `BoardPresence.creatureBodyValue` prices flying at `1.5 + power × 0.3` = 2.1 (× the
     * 1.5 board weight = 3.15) with no reading of whether it is evasive against *this* board — the
     * same fact `ThreatAssessment.evasivePower` reads correctly two features over, where the
     * summoning-sick Dragoon contributes zero. And `CardAdvantage` charges the discarded card the
     * 4th-card marginal, 0.8. Neither number is defensibly wrong on its own; the position is.
     *
     * [com.wingedsheep.ai.engine.knowledge.ExpiringGrantWindow] answers it the way
     * [holdFlashPermanentsForAmbush] answers its own — a
     * [com.wingedsheep.ai.engine.knowledge.TimingVerdict.NoWindow] rather than a discount — and its
     * KDoc carries the argument. The short version is that the dominance claim is *stronger* here
     * than for a card in hand: an ability is not a resource that can be stripped, so it is provably
     * still available at `DECLARE_ATTACKERS`, at the same cost, with strictly more information.
     *
     * **This is also the first window verdict an activated ability has ever received.**
     * `HoldPolicy.verdictFor` resolves an activation to its source permanent's name, and
     * `CardIntentAnalyzer` types any permanent carrying a non-mana activated ability as
     * `Speed.ACTIVATED`, which `windowVerdictFor` declines at its first line. So the `COMBAT_TRICK`
     * branch — whose subject is exactly "a pump wears off at cleanup" — was unreachable for every
     * ability in the catalog, and the mistake `instants-06` pins for an instant went unmeasured for
     * the identical text printed on a creature.
     *
     * Three guards keep the floor honest, any one of which failing hands the decision back to the
     * leaf: every payoff in the effect tree is an until-end-of-turn grant, the ability is
     * instant-speed with a window still ahead, and nothing on the stack points at a permanent we
     * control. It inherits
     * [com.wingedsheep.ai.engine.knowledge.Patience]'s three releases on top — and the hand-size one
     * matters more here than anywhere else, because the commonest cost on this ability shape is a
     * discard, which is free at a full hand. Needs [useCardIntent], like everything else the policy
     * reads.
     */
    val holdExpiringGrantsForCombat: Boolean = false,
    /**
     * Aim a spell or ability at the side of the table its effect is *for*, derived from the effect
     * by [com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer] rather than from the one
     * shape the ranker used to recognise (a fixed stat boost on an activated ability).
     *
     * Four things change, all from the same reading:
     *
     *  1. **Ranking.** A beneficial slot — a damage shield, a pump spell, an evasion Aura — ranks
     *     our own best permanent first. Everything else used to rank as removal, which is how a
     *     Daru Healer spent its "prevent the next 1 damage to any target" on the opponent's
     *     Gustcloak Harrier (2026-10-09 AI-vs-AI log, game 18 turn 26): an opponent's permanent is
     *     always the best *removal* target, and the simulated board does not price a shield.
     *  2. **Wrong-side veto.** A candidate with a mandatory slot whose every legal target is on the
     *     wrong side is dropped, so the card is held: Blossombind on our own Explosive Prodigy
     *     because the opponent had no creatures (game 15 turn 12), Prohibit on our own Treefolk
     *     Healer — above its mana-value cap, so it did nothing at all — at 4 life (game 3 turn 21).
     *  3. **The unkicked cast stays a candidate.** `preferKickerVariants` dropped it whenever the
     *     kicked one was affordable, on the theory that a kicker only adds. A kicker adds an
     *     *effect*, whose target the cast cannot see: kicked Tolarian Emissary destroyed our own
     *     Traveler's Cloak, the only enchantment on the table (game 3 turn 19).
     *  4. **Optional slots can stay empty.** An "up to one / up to N target" slot only takes a
     *     target on the right side, and is left empty when there is none — Tam's Resistance with
     *     only an opposing creature is cast for its Empower Jace without buffing it. A lone optional
     *     slot whose side can't be read is left empty when simulating it empty scores strictly
     *     better than the best target.
     *
     * Every slot the analyzer cannot read confidently is UNKNOWN and keeps the old behaviour
     * (bar the simulated skip in 4).
     * Needs [useCardIntent]: the polarity is read off the card definition, which only the intent
     * catalog can reach.
     */
    val targetPolarityFromEffect: Boolean = false,
    /**
     * The two `BoardPresence.creatureValue` corrections [PRODUCTION_RACECLOCK]'s KDoc named as the
     * reason its arena win came with a puzzle trade — the damaged-creature discount and the flat
     * multiplier on "can't attack". Both are off by default; see
     * [com.wingedsheep.ai.engine.evaluation.CreatureValuation] for what each one is and why the old
     * number was wrong in shape rather than in size.
     *
     * Reaches only the composite evaluator, like every other flag here.
     */
    val creatureValuation: CreatureValuation = CreatureValuation.LEGACY,
    /**
     * Price the hand curve on **business** and lands separately and lower, instead of counting a
     * land as a card and then deleting one to make the land drop balance.
     *
     * The model in one line: *a land on the battlefield is worth more than a land in your hand, and
     * a land in your hand is still worth something.* That makes the land drop positive by
     * construction — the field side already pays 2.1 early and 1.14 late, the hand side gives up
     * [com.wingedsheep.ai.engine.evaluation.CardAdvantage.LAND_IN_HAND] — so it **supersedes**
     * [landDropIsNotCardLoss] rather than stacking with it. With this on, the earmark is not
     * consulted at all.
     *
     * What the earmark got wrong is not its arithmetic but which end it balanced at. It bought
     * neutrality by subtracting the land outright, so a hand of one Forest scored *exactly* what an
     * empty hand scored and 3.0 below a hand of one Grizzly Bears, and `[Forest, Bears]` scored what
     * `[Bears]` scored alone. The land contributed zero, always. An opponent handed the choice of
     * what to strip would take that land — a Duress priced at zero is the shortest proof the number
     * is wrong.
     *
     * The larger prize is **flood**, which the AI cannot currently see at all. Past the one earmarked
     * land the old model counts lands as full cards, so seven lands in hand score `cardValue(6)` =
     * 6.4 — a flooded hand reads as an excellent one. Here the same hand is `cardValue(0) + 7 × 0.5`
     * = 1.5. That is a large behavioural change on every hand containing a land, which is every
     * hand, and it is why this gets a real arena run rather than a puzzle column.
     */
    val priceLandsInHandAsMana: Boolean = false,
    /**
     * Rank every "which card do I keep / take / discard" answer — discard (including cleanup's
     * discard to hand size and connive), scry-to-bottom, "put one into your hand", library search
     * and reorder — by [CardSelectionValue]: a card's worth minus the turns until the player can
     * actually cast it, counting lands in hand, the unspent land drop, the lands left in the
     * library, and whether any source makes the colours it needs.
     *
     * Fixes four misplays from the 2026-10-09 AI-vs-AI log review, all in [DecisionResponder]'s
     * legacy `contextualCardScore`, which read only the number of lands on the battlefield:
     * Orazca Puzzle-Door taking a land over removal with a land already in hand (g11 T7); connive
     * pitching the only land with the drop unspent (g10 T11); a one-land hand discarding its
     * three-drop and keeping a seven-drop (g12 T5); and a hand with only Swamps discarding black
     * cards while keeping five white ones (g20 T11/T13). The untap-limit choice is a question about
     * permanents, not cards, and keeps the legacy ranking.
     */
    val castabilityAwareCardSelection: Boolean = false,
    /**
     * Answer the choices a one-step simulation can't tell apart with what the choice is *for*,
     * instead of with the first option. Three misplays from the 2026-10-09 AI-vs-AI log review:
     *
     * - **Colour and land-type ties** go to the colour that matters. A mana source's choice leans to
     *   its controller's unpaid pips (game 4: Room of Refuge chose white in an R/G deck and tapped
     *   for dead mana for the rest of the game); any other — landwalk, protection, a hoser — leans
     *   to what the opponents have (game 3: Traveler's Cloak granted islandwalk against Forests and
     *   Swamps).
     * - **Card names and creature types** are shortlisted from the cards actually in the game and
     *   only those are simulated, instead of every name in the registry. Ties lean to the
     *   opponents' cards for names (game 9: Lammastide Weave named "A Killer Among Us", the
     *   alphabetically first card, against a Lorwyn deck) and to our own for creature types.
     * - **A pending "skip your draw step" marker** is priced as the card it costs (game 7: Fasting
     *   skipped five draws on two lands, because the choice is made in the upkeep and the simulation
     *   stops before the draw it gives up).
     *
     * Every rule is a tie-break or a missing price, never an override: an option the simulation
     * already scores higher still wins. See [ChoicePriors] for the weights and the information
     * they read — the multiset of each player's hand and library, which is no more than the
     * search's own determinizer assumes.
     */
    val informedChoiceDecisions: Boolean = false,
    /**
     * Choose *how many* cards a selection takes by what they are worth, not by the decision's
     * bounds. Three misplays from the 2026-10-10 engine-vs-engine logs (`production-candidate-expiring`),
     * all in [DecisionResponder]'s generic card-selection fallbacks:
     *
     * - **A search with no more candidates than it may take found nothing.** The pipeline's library
     *   search arrives as an unlabelled "choose up to N", and the fallback took `min` (zero)
     *   whenever `max` was not smaller than the option count. Game 3 turns 19/22/25: a Landscape
     *   sacrificed with [Plains] as the only option, three times, leaving the AI on four lands
     *   with a seven-drop in hand.
     * - **Scry always bottomed a card.** The bottom pile reused the discard path's
     *   `coerceAtLeast(1)`: game 1 turn 12, Lembas bottomed Celeborn the Wise with six lands out
     *   and only lands in hand.
     * - **Surveil never milled.** "Put in graveyard" matched no branch and took zero: Hidden Grotto
     *   (game 1) and Refute Destiny (game 2) kept every card on top.
     *
     * With it on, an unlabelled "choose up to N" takes N, and scry / surveil send away exactly the
     * cards whose [CardSelectionValue] falls below a keep threshold — zero, some or all.
     */
    val selectionCountsByValue: Boolean = false,
    /**
     * Refuse to pay for an until-end-of-turn payoff that nothing can spend this turn: an activation
     * or a combat trick whose every effect wears off at cleanup, in a window where the creature it
     * buys for is not in a combat that is still ahead of it.
     *
     * The leaf score reads an end-of-turn grant as permanent — `BoardPresence` prices deathtouch,
     * +1/+1 or a new land type on the board as it stands, and the board as it stands is before
     * cleanup. So it pays for the grant wherever it is bought, and off a 24-game log review it was
     * bought wherever the AI had spare mana: Esquire of the King's team pump in our precombat main on
     * six turns that declared no attack, Poison Dart Frog's deathtouch on turns the Frog never
     * attacked (four activations in one main phase, two of them on a Frog already granted it), Dream
     * Thrush turning an opponent's tapped land into a Plains on our own turn and staying tapped
     * through their attack at 4 life, Acrobatic Leap cast on a Market Gnome that was not in the
     * combat it was cast in. See [com.wingedsheep.ai.engine.knowledge.ExpiringGrantWindow] for the
     * activation half and [com.wingedsheep.ai.engine.knowledge.HoldPolicy] for the trick half.
     *
     * With [holdExpiringGrantsForCombat] also on, two things change about that flag's deferral
     * floor: it reads the same wider set of shapes (a group pump, a land-type change, an ability
     * that taps its own source as a drawback), and it stops inheriting `Patience`'s long-game
     * release. That release is a bet that a *better card* is coming; the deferral is a claim about
     * a window later *this turn*, which a long game does not weaken — and it was the release that
     * let the Frog's deathtouch through from turn 14 on. Needs [useCardIntent].
     */
    val refuseUnspendableGrants: Boolean = false,
    /**
     * Blocking local search may not add a chump block — a blocker that dies while everything it
     * blocked survives — unless the life it saves is life we need: this hit is lethal, or it leaves
     * us dead to the attack after (`CombatAdvisor.isLifeInDanger`, counting every creature that
     * will have untapped by then rather than only today's untapped ones).
     *
     * Fixes the high-life chump blocks in the 2026-10-09 AI-vs-AI logs: a 2/3 in front of a 5/5
     * first-striking trampler at 18 life (it saved three points and lost the creature), a 0/3 wall
     * in front of a 3/3 at 18, a 1/1 in front of a 2/2 at 12, a 3/1 in front of a 6/4 at 20 with
     * the opponent at 8, a 1/1 in front of a 2/3 at 25. None came from the chump passes — every
     * one was a local-search "add a blocker" mutation the one-ply evaluator scored a fraction of a
     * point higher than taking the hit. The evaluator prices a creature by what it is worth on the
     * board after this combat; it cannot see that a creature alive next turn blocks again, so it
     * sells bodies for life it does not need. The chump passes already encode the policy ("chump
     * only when facing lethal"); this stops the search from routing around it.
     *
     * A losing block the heuristic seed already chose is left alone — the gate is on what search
     * *adds*. Read off the simulated combat, not predicted, so first strike and deathtouch count.
     */
    val chumpOnlyWhenInDanger: Boolean = false,
    /**
     * Price life by the opponent's clock when blocking: after the blocks are chosen, add a chump
     * block whenever the creature it costs is worth less than the bodies it saves on the
     * opponent's **next** attack (`CombatAdvisor.clockChumps`).
     *
     * Production game `5ae3888c` (2026-10-14, Reality Fracture draft) turn 14: at 12 life the AI
     * took ten from a 10/9 reach rather than chump it with a 2/1, with a 6/4 menace on the other
     * side about to join in. At 2 life, surviving the next attack takes three bodies (the 10/9 and
     * both halves of the menace pair); at 12 it takes one. It went to 2 and lost. The survival
     * passes only fire when *this* hit is lethal, and [chumpOnlyWhenInDanger]'s next-turn test let
     * every creature chump next turn and gave a menace attacker one blocker, so it read the 2-life
     * line as safe and kept local search from adding the chump the evaluator wanted.
     *
     * With this on the old proactive chump pass is replaced: each candidate chump is compared by
     * creature value spent now plus the least value we would have to chump away to survive the
     * attack after (`CombatMath.survivalChumpCost`, from the life and blockers the plan leaves).
     * Far from the clock that cost is zero and nothing is added; dead either way, nothing is
     * added; and when our own next attack is lethal through their remaining blockers the race is
     * ours and the bodies stay home to swing. Pinned by `ClockChumpBlockTest`.
     */
    val chumpForTheClock: Boolean = false,
    /**
     * Stop charging a permanent cast at sorcery speed as card loss — [landDropIsNotCardLoss]'s
     * argument, one card type further.
     *
     * Casting a creature in our own main phase does not spend a card, it moves one from the zone
     * `CardAdvantage` prices to the one `BoardPresence` prices. Charged as card loss, the move only
     * happens when the permanent's board value beats what the hand curve says the card was worth
     * *held* — and at the empty-hand cliff that is 3.0 (1.0 → `concave-hand-2`'s −2.0), more than a
     * summoning-sick 1/1 or a mana rock is worth on any board. So the AI sat on its last creature for
     * turns with ten lands untapped: Wose Pathfinder for five turns while six attackers killed it
     * (2026-10-09 logs, game 21 T19–T23), Hecteyes at 2 life with its only spare blocker in hand
     * (game 23 T21), Changeling Wayfinder with nine lands (game 15 T22/T24). The same charge one rung
     * up — 1.5 for the second card — is what kept a 1/1 pinger in hand next to two other cards
     * (game 13 T14) and a Dragonstorm Globe uncast for eight turns (game 9).
     *
     * The hand curve is the right price for a card whose value is the *option* of casting it: an
     * instant waiting for its window, a counterspell, a trick. A sorcery-speed permanent with the
     * mana to cast it has no window to wait for — passing just moves it to a later main phase with
     * the same mana and less game left, and mana unspent at end of turn is worth nothing. So
     * `Strategist` refunds exactly what the evaluator charged for taking that card out of hand
     * (`evaluate(root) − evaluate(root without the card)`), and only for a cast that put the card
     * onto our battlefield from our own main phase with the stack empty. The board side then decides
     * alone, the way [landDropIsNotCardLoss] lets `Tempo` decide the land drop. Instants, sorceries,
     * flash plays on the opponent's turn and an Adventure's spell half are untouched — their hand
     * value is real option value.
     */
    val permanentCastIsNotCardLoss: Boolean = false,
    /**
     * Score `ThreatAssessment`'s evasion term the way it reads after an attack, so attacking with a
     * flier the opponent cannot block stops reading as a loss.
     *
     * An attack plan is scored on the post-combat state, and two things in the evasive-power term
     * read that state wrong:
     * - **It dropped every tapped attacker.** Everything that just attacked is tapped, so sending a
     *   flier the opponent cannot block erased exactly the evasion that made the attack free.
     *   `ThreatAssessment.attackPotential` already refuses to filter by tapped for this reason; this
     *   applies its argument to the evasion term. The defenders' tapped fliers still do not count —
     *   a tapped creature genuinely cannot block.
     * - **It counted a flier that can't block as air cover.** Aesthir Glider at home "blocked" the
     *   opponent's fliers, so attacking with it read as opening the skies.
     *
     * At 0.5 a point under the 1.2 threat weight the first costs 0.6 per point of power, more than
     * the 0.5 a point of opponent life above 15 is worth, so the AI sat on its fliers: three to four
     * of them into a board with no flier or reach for three turns running (AI game-log review
     * 2026-10-09, game 21 turns 12–16), and a can't-block Aesthir Glider held home while the
     * opponent's only flier was tapped (game 22 turn 13).
     *
     * Reaches only the composite evaluator, like every other evaluator flag here.
     */
    val evasionAfterAttacking: Boolean = false,
    /**
     * Stop spending an until-end-of-turn pump that nothing this turn can use. Two misplays from the
     * 2026-10-10 engine-vs-engine logs (`production-candidate-expiring`):
     *
     * - **An untargeted team pump was never a combat trick.** Rabbit Response ("creatures you
     *   control get +2/+1 until end of turn") lowers to a group `ForEach`, which `EffectWalker`
     *   treats as a leaf, so `HoldPolicy` never saw a trick and the AI cast it in its own
     *   declare-attackers step after declaring no attack (game 1 turn 13). With this on it reads
     *   as one ([com.wingedsheep.ai.engine.knowledge.CardIntent.expiringGroupPump]), sits the fight
     *   out when no creature of ours is attacking or blocking, and any trick in our own
     *   beginning-of-combat step defers to declare attackers.
     * - **An optional payment for an end-of-turn grant is bought whatever it lands on.** Voltstorm
     *   Angel paid {E}{E} at the beginning of combat the turn it was cast (game 3 turn 15), and the
     *   mode the AI picks there — vigilance and lifelink on the Angel — lands on a creature that
     *   cannot attack: the leaf prices the grant as permanent and energy not at all. With this on,
     *   `DecisionResponder` strips the yes branch's end-of-turn grants on creatures that cannot
     *   attack or block this turn and declines unless what is left still beats no; a bare tie that
     *   spent energy also goes to no.
     *
     * Not covered here: a creature that *can* attack but then doesn't — [pumpsNeedAPlannedAttack]
     * reads the attack plan for that. Needs [useCardIntent] for the trick half.
     */
    val holdUnusablePumps: Boolean = false,
    /**
     * Under [holdUnusablePumps], a grant bought at our own beginning of combat is only spendable on
     * a creature the attack plan would actually send.
     *
     * [holdUnusablePumps] strips end-of-turn grants on creatures that *cannot* attack; one that can
     * attack but will not still counted. 2026-10-10 engine-vs-engine logs
     * (`production-candidate-expiring`), game 3 turn 19: Voltstorm Angel, no longer summoning
     * sick, paid {E}{E} at the beginning of combat and the AI then declared no attackers — energy
     * spent on a grant nobody used.
     *
     * With this on, a yes/no answered at our own beginning of combat walks the yes branch to
     * declare attackers and asks `CombatAdvisor` — the same planner `Strategist` will consult a
     * moment later — which creatures it would attack with. Grants on creatures left out of that
     * plan are stripped the way [holdUnusablePumps] strips grants on creatures that cannot attack.
     * The plan is read only when some new grant lands on a creature able to attack, and never
     * from inside another simulation, so the attack search runs at most once per real decision.
     */
    val pumpsNeedAPlannedAttack: Boolean = false,
    /**
     * [pumpsNeedAPlannedAttack]'s claim for an **activated ability**: before our attack — our
     * precombat main or beginning of combat — an activation whose every payoff is an
     * until-end-of-turn creature grant is floored below passing unless the attack plan, read off
     * the post-activation board, sends a creature the grant landed on — and, for an instant-speed
     * ability, one the plan would *not* have sent without it. A creature that attacks either way
     * can be pumped once it is attacking, with strictly more information.
     *
     * Off a production game (2026-10-14, Reality Fracture draft, turn 15): at 2 life, Shatterwing
     * Pegasus's `{4}{W}: Creatures you control get +1/+1 until end of turn` in our precombat main,
     * then no attack. The leaf had stopped pricing it ([CreatureValuation.expiringStatsNeedAFight]),
     * but the rollouts still did: a playout attacks with `CombatSeed`, read off the pumped board,
     * while the attack actually declared is `CombatAdvisor`'s. This asks `CombatAdvisor`. The deferral
     * floor ([holdExpiringGrantsForCombat]) normally holds such a pump until beginning of combat;
     * at lethal on board it is released, which is how this one got through in the main phase.
     *
     * The attack search runs once per qualifying candidate, only on our own turn before attackers
     * are declared, never inside a nested simulation. See `Strategist.pumpLeftHomeByThePlan`.
     */
    val activatedPumpsNeedAPlannedAttack: Boolean = false,
    /**
     * Choose each attacker's **defender**, not only whether it attacks: an opposing planeswalker is
     * a target worth hitting, priced as the ongoing engine it is ([PlaneswalkerThreat]).
     *
     * Off a production game (`8522de5e`, 2026-10-14, Reality Fracture draft): the opponent's
     * Garruk, Veiled Butcher sat on the board for eighteen turns, shrinking our only flier with its
     * +2 every turn and making us discard with its −3. The AI's one real attack, turn 16, sent
     * Traxos at the player on 22 life while Garruk stood at 4 loyalty and a Jace token at 2. Before
     * this, `CombatSeed` aimed every attacker at the lowest-life player, and the attack local search
     * only added or removed attackers — no plan the AI ever scored hit a walker. With nothing able
     * to block, the search did not run at all.
     *
     * With this on, the seed sends attackers that will connect at the walker their damage hurts
     * most whenever that beats the life they would have taken, by the evaluator's life curve
     * ([CombatSeed.aimAtPlaneswalkers]) — so a nearly-won race keeps its damage and a lethal alpha
     * strike is untouched — and the local search can also retarget each attacker or add one at a
     * walker, scoring every plan through the engine (blockers included). The search now also runs
     * when a walker is in reach and nothing can block. Pinned by `AttackPlaneswalkersTest`.
     */
    val attackPlaneswalkers: Boolean = false,
    /**
     * Treat our own planeswalkers as things worth defending — and worth spending before they die —
     * pricing each by [PlaneswalkerThreat], the same primitive [attackPlaneswalkers] aims with.
     *
     * Off a production game (`2e28f192`, 2026-10-14, Reality Fracture draft): turn 6 the AI cast
     * Jace's Machinations and made a Jace token at 8, −3 to 5; an opposing 2/1 attacked it on turns
     * 7 and 9 and the AI never contested. On turn 8, Jace at 3 facing that 2/1 plus a lifelinker
     * that would be ready next turn, it surveilled (−1, leaving 2) rather than drawing (−3), and
     * the token died with its last two counters unspent. Game `5ae3888c` left a Jace token at 1
     * loyalty for the opponent to pick off the same way. Three blind spots, each closed here:
     *
     * - **The evaluator could not see loyalty below its floor.** `max(4, prior + 0.8 × loyalty)`
     *   priced a Jace token at 1 like a fresh one. With this on a walker is priced continuously
     *   in loyalty, net of the damage the next opposing attack pushes through its controller's
     *   untapped blockers ([PlaneswalkerThreat.boardValue] / [PlaneswalkerThreat.expectedDamage]):
     *   a walker that attack kills is worth nothing, so spending its loyalty now beats keeping it
     *   ("use it or lose it"), a blocker kept home for it counts, and an attack that taps the
     *   walker's defenders pays for it.
     * - **The minus-only refund ([fuelLoyaltyIsNotBoardValue]) paid for the walker's death.** It
     *   handed back the spent counters as if the walker kept them — so a −1 that left the token
     *   dead to the next attack scored like one that left it safe. It no longer refunds a walker
     *   the activation leaves doomed ([PlaneswalkerThreat.doomed]).
     * - **No block was ever made for a walker.** The block heuristic (also the opponent model the
     *   attack search simulates against) priced blocks by creatures and life only, counted damage
     *   aimed at a walker as damage to the player, and [chumpOnlyWhenInDanger] vetoed any chump
     *   while life was safe. With this on, damage at a walker is the walker's, a block on an
     *   attacker aimed at one is worth the [PlaneswalkerThreat.damageValue] it saves — a chump or
     *   trade when the walker is worth more than the body, nothing for a near-dead token — and the
     *   chump veto lets such a block through. Pinned by `DefendPlaneswalkersTest`.
     */
    val defendPlaneswalkers: Boolean = false,
    /**
     * Spend a planeswalker whose every loyalty ability costs loyalty — the empower-Jace token,
     * "[−1]: Surveil 1. [−3]: Draw a card." — instead of sitting on it.
     *
     * Off the 2026-10-15 production games: across 95 games the AI passed its own main phase 148
     * times with the token's "−1: Surveil 1" affordable and 15 times with "−3: Draw a card"
     * affordable (`016656ce` turns 12–28, `0529ed74` turns 5–13, `3b0479cb` turn 13 with both on
     * offer), while the humans activated theirs ~190 times. [fuelLoyaltyIsNotBoardValue]'s refund
     * covered only a walker that survives its activation, so a −1 at one loyalty or a −3 at three
     * was charged the whole walker for one card; a surveil at two or more scored an exact tie with
     * passing, because nothing the evaluator reads changes when a card is looked at; and a minus
     * granted by a FRA "Way of the X" card was not recognised as a loyalty ability at all.
     *
     * With this on, a loyalty activation of such a walker is priced, from the position it was
     * made in, as what it buys: the static gain of the leaf over the same position with the loyalty
     * already spent (the walker gone when that was its last counter), plus a small value per card
     * surveilled or scried ([Strategist] `fuelWalkerSpend`). Its value *is* its loyalty, so cashing
     * the last counters in for a card is a card, not a card minus a walker — and with no + ability
     * there is nothing else to save them for. A draw outbids a surveil whenever both are on offer.
     * The one reason to hold: when the next opposing attack would be lethal to us and the walker
     * is the other thing it could hit, an activation that kills the walker is floored below
     * passing. Loyalty abilities granted by other permanents (`GrantActivatedAbility`) count both as
     * the walker's own activations and, a granted + ability, as the refuel that makes it no longer
     * fuel-only — so a Jace token under Way of the Pyromancer keeps its loyalty as before.
     * Pinned by `LoyaltyActivationAiTest`.
     */
    val spendFuelWalkers: Boolean = false,
    /**
     * Price a planeswalker — above all an opponent's — as the engine it is: by what it keeps doing
     * and how close it is to its ultimate, not by the pile of loyalty on it ([PlaneswalkerThreat]).
     *
     * Off the 2026-10-15 production games: `52f175b0` turns 15–21, The Theorist, Jace Beleren
     * (+1 / −2 / −6) climbed to its ultimate and made 11/11 Illusions while the AI attacked the
     * player; `4b240f7a` turn 14, No Admittance killed a Jace token rather than set The Theorist
     * at 4 back to 1 — the same Theorist whose −6 later pumped the team for 58 damage. Three
     * mis-shaped terms put a minus-only Jace token level with or above a real engine:
     *
     * - **An engine's ultimate counted only once it was in reach.** [defendPlaneswalkers]'s board
     *   value and [attackPlaneswalkers]' aim priced an ultimate as a flat 2.0 at loyalty ≥ its
     *   cost and nothing a turn short of it, so damage that set The Theorist back four turns was
     *   worth only the counters it removed. Now its ultimate is a threat worth 0.8 per loyalty it
     *   costs, divided by one plus the turns its best + ability still needs ([PlaneswalkerThreat.ultimateThreat]).
     * - **A minus-only walker's counters were priced like an engine's** — 0.8 each, plus the flat
     *   2.0 for its −3 "ultimate" being in reach — though three of them buy one card. Now 0.4 each
     *   and no top-ability threat. Killing the token also does not stop the deck that empowers it:
     *   the next "empower Jace" makes a new one, and the AI reads no hidden hand to guess at it.
     * - **On the board an engine was worth its loyalty plus a 1.6 floor** — so The Theorist at 1
     *   was 2.4, below a big Jace token. Now an engine is worth at least the 4.0 [attackPlaneswalkers]
     *   already priced it at, and every ability is read off the battlefield, granted ones included
     *   (the FRA "Way of the X" cards — a Way of the Pyromancer "+1: Add {R}" makes the token an engine;
     *   a granted minus does not).
     *
     * One reading for every question: the evaluator's walker value (removal targets, the attack
     * search, Mabel's "remove up to three counters"), the attack seed's aim, and blocks for our own
     * walkers. Pinned by `OpposingWalkerThreatTest`.
     */
    val walkersPricedAsEngines: Boolean = false,
    /**
     * Count the land drop still to come as mana when [sequenceLandsByUsableMana] decides whether
     * tapped lands were idle — so playing an untapped land can never score below passing.
     *
     * The idle-mana refund asks whether anything in hand would become castable if the tapped lands
     * untapped, and it read the answer off the battlefield alone. Playing a land slid that window up
     * by one: tapped out on four lands holding only 5-drops, the four tapped lands were refunded as
     * idle (+1.2); play the fifth and the 5-drops became "castable but for the tapped lands", the
     * refund vanished, and the land drop lost to passing. AI game-log review 2026-10-10 (profile
     * `production-candidate-expiring`), game 3 turn 11: after tapping out for Aerie Auxiliary the AI
     * passed both main phases with "Play Shattered Landscape" on offer. Rollouts cannot break the
     * tie, because the playout policy plays the land on both branches.
     *
     * See [com.wingedsheep.ai.engine.evaluation.BoardPresence]'s `landSequencing`. Only the states
     * *before* a land drop move; every post-drop state, and so every tapland-vs-basic comparison,
     * scores as before. Needs [sequenceLandsByUsableMana]; reaches only the composite evaluator.
     */
    val pendingLandDropIsMana: Boolean = false,
    /**
     * Answer an "up to N targets" decision with as many targets as help, not always exactly one.
     *
     * `DecisionResponder` simulated each legal target alone and returned the best single one, so
     * every multi-target requirement got one target whatever its maximum: Aerie Auxiliary's
     * "support 2" put its counter on one creature with a second friendly one standing beside it
     * (2026-10-10 AI-vs-AI logs, game 3 turns 11 and 25), and a mandatory "two target creatures"
     * trigger was answered with an illegal single target. With this on, the answer grows greedily
     * from the best single pick: each round adds the remaining candidate whose simulated result is
     * best, and stops when nothing improves on the answer so far or the maximum is reached — so a
     * counter is never handed to the opponent's creature just because a slot was free. Below the
     * requirement's minimum a legal pick is added whatever it scores.
     *
     * The decision half only. `Strategist` fills the targets of a spell or ability it casts the
     * same way, which this leaves alone.
     */
    val fillUpToMaxTargets: Boolean = false,
    /**
     * Refuse an activated ability whose whole payoff is a search of our own library when nothing in
     * that library matches — a fetch land with its basics gone.
     *
     * 2026-10-10 AI-vs-AI logs, game 3 turn 17: Seething Landscape (search for a basic Island, Swamp
     * or Mountain) was cracked in response to Spell Stutter from a Forest/Plains deck, losing a land
     * for nothing. The leaf score was against it; the likeliest reason it won anyway is rollout
     * noise, since the activation's shuffle reorders the library and unpairs its playouts from the
     * pass line's. With this on, `HoldPolicy` floors such an activation below
     * passing. Only the whole-payoff shape is refused: tap/mana/life/sacrifice-self costs, a search
     * pipeline and nothing else, from a non-creature source. See
     * [com.wingedsheep.ai.engine.knowledge.DeadSearch]. Needs [useCardIntent].
     */
    val refuseDeadSearches: Boolean = false,
    /**
     * Stop charging a minus-only planeswalker's loyalty as board value when it spends it.
     *
     * The board evaluator prices a planeswalker at its loyalty (0.8 a counter before the
     * board-presence weight), so a −N loyalty ability has to buy more than N counters' worth of
     * visible board to beat passing. The empower-Jace token of Reality Fracture ("−1: Surveil 1.
     * −3: Draw a card.") never could: surveil changes nothing the evaluator reads, and one card in
     * hand is worth less than three counters. In the 2026-10-10 `live` AI-vs-AI logs (FRA vs BLB,
     * game 2) it was offered every main phase from turn 5 to turn 24 and never activated, not even
     * with its controller at 1 life. Walkers with a + ability are fine — the + adds loyalty, and a
     * minus there really does trade against it.
     *
     * With this on, `Strategist` refunds what the evaluator charged for the spent counters when
     * every printed loyalty ability of the source costs loyalty (its loyalty is only a budget of
     * activations, and one skipped is lost) and the walker survives the activation. Spending its
     * last counter still costs the walker. Needs [useCardIntent].
     *
     * Measured: `just arena production-candidate-expiring production-candidate-fuelloyalty 150 FRA`
     * (FRA, where the token appears) — pair win 48.7%, CI [44.7%, 52.0%], 2 timeouts scored as
     * draws: not distinguishable from parity, as expected of a fix that only touches games with a
     * Jace token in them. Shipped for the misplay, not for a measured win; `LoyaltyActivationAiTest`
     * pins the decision. `just arena-puzzles` unchanged.
     */
    val fuelLoyaltyIsNotBoardValue: Boolean = false,
    /**
     * Score a land drop by the best spell it makes castable, not only by the land.
     *
     * The search is one action deep, so "play the land, then cast the five-drop it pays for" is two
     * decisions, and the first is taken without seeing the second: the land leaf scores as a land,
     * a cheaper spell castable *now* scores as a creature, and the cheap spell goes first. Once it
     * has, the five-drop is out of reach for the turn. 2026-10-12 AI-vs-AI logs under [LIVE], game 1
     * turn 10: on four lands with a Mountain in hand, the AI cast Boggart Sprite-Chaser, then played
     * the Mountain, then *evoked* Shriekmaw for the kill — where land first, then the hard cast,
     * makes the same kill and keeps a 3/2 fear body. Rollouts broke the close call either way
     * (land first in four of five reconstructions).
     *
     * With this on, `Strategist` simulates, from each land-drop leaf in our own main phase, every
     * spell that becomes affordable only after the land, and the land drop scores as the best of
     * itself and those follow-ups (each adjusted as its own decision would adjust it). Spells that
     * were already castable are not looked through: the land adds nothing to them, and counting
     * them would argue land-first even where the order is a real choice (a landfall creature cast
     * before the land). Bounded by the decision budget; positions with no land drop pay nothing.
     *
     * The one exception is an already-castable X spell or ability, credited at the X values only the
     * land's mana reaches (2026-10-31 AI-vs-human Momir games: the avatar activated for X=4, then
     * the land played — one X short every turn). `LandDropRaisesXAiTest` pins it.
     */
    val landDropUnlocksSpells: Boolean = false,
    /**
     * Refuse an activated ability whose whole payoff provably lands on nothing — [refuseDeadSearches]
     * generalised past library searches.
     *
     * 2026-10-10 AI-vs-AI logs under [LIVE]: Oakhollow Village's "{G}, {T}: put a +1/+1 counter on
     * each Frog, Rabbit, Raccoon, or Squirrel you control that entered this turn" activated on four
     * turns when none had entered (game 1, turns 19–25); Mandibular Kite re-equipped to the Eldrazi
     * Repurposer already wearing it (game 3 turn 19, four mana for nothing); Dúnedain Blade moved
     * three times in one postcombat main phase (game 1 turn 32). With this on, `HoldPolicy` floors
     * below passing: a group effect (counters, tap/untap) over a battlefield group nothing matches,
     * an attach to the permanent's current host (CR 701.3b: it does nothing), and an equip in our
     * postcombat main of an Equipment already activated this turn. A 2026-10-11 BLB-vs-LTR log added
     * a fourth shape: Dúnedain Blade shuffled between two creatures precombat on turns 22 and 24 with
     * nothing attacking, so an equip in our precombat main that moves an attached Equipment onto no
     * better an attacker (can't attack, or adds no evasion over a holder that can) is floored too.
     * Only plain-resource costs (mana, tap, life). See [com.wingedsheep.ai.engine.knowledge.EmptyPayoff]. Needs [useCardIntent].
     *
     * Measured 2026-10-10: `just arena production-candidate-expiring production-candidate-emptypayoff
     * 150` (BLB, seed 20260727) — 75W-75L-0D, every pair split, pair win 50.0% CI [50.0%, 50.0%],
     * 0 illegal actions, no timeouts. A paired run where every pair splits means the two agents played
     * identical games: the floor never changed a decision in BLB sealed on that seed (Oakhollow
     * Village is the only BLB card in its reach, and Equipment is scarce there). It is a no-op there,
     * not a demonstrated gain; the evidence for it is the three logged positions, pinned by
     * `EmptyPayoffTest`. `PuzzleSuiteTest` unchanged (it runs [PRODUCTION]).
     */
    val refuseEmptyPayoffs: Boolean = false,
    /**
     * Spend mana that would otherwise go unused on drawing cards, in the last window that can —
     * [cashCantripsInTheEndStep]'s argument carried to the two shapes it could not reach.
     *
     * 2026-10-11 AI-vs-AI logs under [LIVE]. Game 3, turns 1–13: Sleight of Hand ({U} sorcery) held
     * for seven turns and never cast, on turn 11 with five untapped lands and nothing else to do —
     * a card-selection spell scores about zero, so it ties with passing and loses, and the end-step
     * window is one a sorcery can never use. Game 2, turn 11: Omashu City's "{4}, {T}, Sacrifice
     * this land: Draw a card" activated in our precombat main with Pillar Launch and Cunning
     * Maneuver in hand, tapping five of six lands; a creature a trick could have saved traded on the
     * opponent's turn.
     *
     * With this on, `HoldPolicy` gives a sorcery-speed draw or card-selection spell the end-step
     * bonus in our postcombat main on an empty stack when no instant-speed card in hand wants the
     * mana — and `Strategist` drops that bonus whenever any other candidate beats passing on its
     * own, so it never displaces a threat or a land drop. A wish — a card from outside the game into
     * hand — is the same card-for-a-card trade and gets the same bonus, but only while the sideboard
     * holds a card it can take (2026-10-14, game `2e28f192`: Extrapolate the Impossible held from
     * the opening hand to the end, pinned by `HiddenZoneToHandAiTest`). An instant-speed activated ability that
     * only draws gets the end-step bonus at the opponent's end step, and is floored below passing
     * before it while an instant-speed card is in hand (lethal on board or a full hand releases
     * the hold). A this-turn impulse (Act on Impulse) gets its own idle bonus
     * (`HoldPolicy.IDLE_IMPULSE_WINDOW`) in either main phase of ours while the mana beyond its cost
     * could play what it exiles, and an instant-speed impulse — a spell, or an activation like Scion
     * of Opulence's — is refused on an opponent's turn, where its cards would evaporate unplayed
     * (`ThisTurnImpulseReadingAiTest`).
     * Needs [useCardIntent].
     *
     * Measured 2026-10-11: `just arena production-candidate-expiring production-candidate-idledraw
     * 100` (BLB, seed 20260727) — 48W-51L-1D for the baseline, pair win 48.5% CI [45.0%, 52.0%]
     * (the flag's side 51.5%), 0 illegal actions, one 600 s timeout scored as a draw. A CI spanning
     * parity; the evidence is the two logged positions, pinned by `DrawWithIdleManaTest`.
     * `PuzzleSuiteTest` unchanged (it runs [PRODUCTION]).
     */
    val drawWithIdleMana: Boolean = false,
    /**
     * Price a land in hand by whether a land drop will ever reach it, and charge the spell thrown
     * away when a modal double-faced card is played as its land face.
     *
     * 2026-10-12 AI-vs-AI logs under [LIVE]. Game 3 turn 1: `PlayLand(Drowner of Truth,
     * asBackFace=true)` with Forest, Mountain and Shattered Landscape in hand; turn 13 Pinnacle Monk
     * went in as a seventh land with the Monk castable next turn. Game 2 turn 9: Mirkwood Nurturer's
     * optional "return up to one other target permanent you control" sent its own tapped Plains
     * back for a +1/+1 counter with Hobbit Hole and Forest already in hand — a land drop lost for
     * the rest of the game.
     *
     * Three parts, one idea — a land in hand is worth the land drop that will play it:
     *  - `CardAdvantage` counts a land past the drops of this turn and the next two as a tenth of a
     *    card instead of a whole one. Earmark model ([landDropIsNotCardLoss]) only.
     *  - Playing a modal DFC whose front is a spell as its land face costs that spell's hand value.
     *    With a real land in hand the earmark sat on the real land and the play was card-neutral,
     *    so `CardAdvantage` charges it; as the only land it was already a lost card, refunded when
     *    its controller is behind on lands (the spot the land face is printed for). And
     *    `BoardPresence`'s idle-mana refund still counts the thrown-away spell as something the
     *    tapped mana was for — otherwise playing it away "freed" every tapped land, which is what
     *    tipped the turn-13 Monk. Needs [landDropIsNotCardLoss] and [sequenceLandsByUsableMana].
     *  - `DecisionResponder` declines an optional target whose pick returns one of the AI's own lands
     *    to a hand whose other lands already cover this turn's and next turn's drops. A static
     *    evaluation sees that line lose one land for one turn; it loses the land drop for good, and
     *    a +1/+1 counter outscores a fifth land on the evaluator's one-turn scale, so no honest
     *    re-pricing of the hand alone flips it.
     */
    val surplusAwareLands: Boolean = false,
    /**
     * Price **how close each library is to running out** — the evaluator's `LibraryClock` term:
     * nothing from three cards up, then steeply toward an empty library, which scores as most of a
     * loss. Milling ourselves out is bad, milling an opponent out is good.
     *
     * 2026-10-31 AI-vs-human review, game a7fc150e (Momir Basic) turn 13: the avatar flipped
     * Territorial Bruntar, then the AI played a Plains. Bruntar's landfall exiles until a nonland
     * card, and a Momir library is all basics, so all 48 cards went; it decked out at 20 life. No
     * evaluator term read the library, and the loss only comes at the next draw step.
     *
     * Also keeps the Momir avatar's land-first wait ([landDropUnlocksSpells]'s X half) from holding
     * the activation for a land drop that would drain the library. `LibraryClockAiTest` pins both.
     */
    val libraryClock: Boolean = false,
    /**
     * Price **mana banked in a permanent that sacrifices itself to make it** — Treasure, Gold, an
     * Eldrazi Spawn — as mana: the evaluator's `OneShotMana` term, half the next land drop on the
     * controller's land curve, and a full land drop's worth when it is the mana a spell in our own
     * hand is one short of. Clue, Food and Blood pay out a card or life, not mana, and stay out.
     *
     * #4116 (choose-N modal modes): a mode that makes a Treasure scored as nothing worth having —
     * [Tempo][com.wingedsheep.ai.engine.evaluation.Tempo] counts lands only, and the board prior
     * read the token as a 0.7-point mana rock whatever the hand held. Gala Greeters' alliance
     * trigger took 2 life at 20 over a Treasure with a four-drop in hand on three lands.
     * `TreasureValueAiTest` pins it.
     */
    val oneShotManaIsMana: Boolean = false,
    /**
     * Price a **payoff by the fuel beside it**: the evaluator's `SynergyPresence` term, three quarters
     * of a board point per unit of fuel (up to four) for every permanent that rewards a resource — creatures
     * dying, tokens, creatures entering, life gain, instants and sorceries, +1/+1 counters, the
     * graveyard — counting the controller's other permanents that feed it and, for our own seat
     * only, half a unit per feeder in hand. Read structurally by `SynergyAxes`.
     * Lands that want other lands (the Urza lands, Loci) are priced by the extra mana they make.
     *
     * Without it a Blood Artist beside four tokens and one on an empty board are the same 0/1, so
     * removal has no reason to aim at an assembled engine, nothing tells the AI to keep its only
     * sacrifice outlet, and casting the payoff ahead of the cards that feed it earns nothing until
     * the rollout happens to reach the triggers. `SynergyPresenceAiTest` pins it.
     */
    val payoffsReadTheirFuel: Boolean = false,
    /**
     * Price a board whose attackers **end the game on contact** — creatures of ours that can attack
     * now and carry "whenever this creature deals damage to an opponent, that player loses the
     * game" (granted by Vraska, Scheming Gorgon's −10, printed on Phage the Untouchable), more of
     * them than the defenders have blockers: the evaluator's
     * [com.wingedsheep.ai.engine.evaluation.FinisherStrike] term, a near-win in life units.
     *
     * Without it the −10 read as a planeswalker spent for deathtouch: with Vraska at 10 and three
     * Grizzly Bears into one, the AI took the +2. `FinisherReadingAiTest` pins it.
     */
    val finishersEndTheGame: Boolean = false,
    /**
     * Price their creatures **marked for a sweep we hold** — an opposing creature carrying a
     * counter that a card in our hand destroys on entry (Tetzimoc, Primal Death's prey counter):
     * the evaluator's [com.wingedsheep.ai.engine.evaluation.MarkedForRemoval] term, a share of the
     * creature's board value already claimed. And in our own main phase, an ability activated from
     * a card in our hand that keeps it there (the prey counter's "{B}, reveal this card") scores as
     * at least casting that card right after it — `Strategist`'s enabler follow-up.
     *
     * Without it a prey counter moved no evaluated number, so with seven mana the AI cast Tetzimoc
     * bare beside a Serra Angel instead of marking it for {B} first. `MarkedForRemovalValueAiTest`
     * pins it.
     */
    val marksBeforeTheSweep: Boolean = false,
    /**
     * Price cards **suspended** in exile — the evaluator's
     * [com.wingedsheep.ai.engine.evaluation.SuspendedCards] term: what the free cast will be worth
     * and what the card does while its time counters come off, discounted per turn of waiting. And
     * judge suspending as `Strategist.suspendCredit` does: the card is deployed, not spent, and a
     * card we could soon cast from hand is worth suspending only if that beats holding it.
     *
     * Without it a suspended card was worth nothing, so the AI never suspended anything: holding
     * Ancestral Vision with one Island, it passed. `SuspendedCardsAiTest` pins it.
     */
    val suspendedCardsAreComing: Boolean = false,
    /**
     * Price cards a pending delayed trigger returns to the battlefield at a coming step — the
     * evaluator's [com.wingedsheep.ai.engine.evaluation.DueBack] term. A creature we blink out of
     * the way of removal is a little late, not lost; one of theirs we slide away is back soon, not
     * gone.
     *
     * Without it exiled until the end step scored like dead, and a card worse; only the playouts saw
     * the return. So the AI let Murder take a Hill Giant or a Cloudkin Seer with Liberate in hand and
     * the mana for it open. `DueBackAiTest` pins it.
     */
    val exiledPermanentsComeBack: Boolean = false,
    /**
     * Price turns the turn order doesn't show — extra turns waiting to begin and real turn skips —
     * the evaluator's [com.wingedsheep.ai.engine.evaluation.TurnsToCome] term: each is a draw, an
     * untap and land drop, and a swing with the taker's board.
     *
     * Without it "target player takes an extra turn" changed no evaluated number, so the AI held
     * Time Warp and Walk the Aeons with the mana up on all but its best boards, and a skipped turn (Meditate) cost nothing.
     * `TurnsToComeAiTest` pins it.
     */
    val extraTurnsAreTurns: Boolean = false,
    /**
     * Score a play that **flips a coin** as the average of its outcomes rather than as the one the
     * simulated state's own generator happens to give — which is also the one the real flip will
     * give, so the AI was reading the coin before flipping it. See `Strategist.otherFlips`. With it,
     * a second activation of an ability already waiting on the stack that adds nothing to the board
     * counts as passing (`Strategist.alreadyWaiting`), so a free flip is not piled on itself.
     * `CoinFlipDecisionAiTest` pins it.
     */
    val coinFlipsWeighBothSides: Boolean = false,
    /**
     * Cast **enablers before what they discount**: in our own main phase a spell scores as at
     * least the best spell it makes cheaper (or castable), judged from the position right after it
     * — the same credit [landDropUnlocksSpells] gives a land.
     *
     * 2026-10-14 Reality Fracture draft logs, `LIVE`, game `8522de5e` turn 10: Traxos, Academy
     * Guardian ("costs {2} less if you've cast a noncreature spell this turn") cast for its full
     * {3}{U} with Tam's Resistance ({1}{G/U} sorcery) in hand. Tam's first and Traxos second cost
     * the same four mana and add a +1/+1 counter and four Jace loyalty. A one-ply search sees
     * Traxos beat Tam's on its own and never sees the pair. Read off the engine's enumerated price,
     * so it covers "spells cast this turn" discounts and cost reducers alike, and it only follows
     * cards already in hand. A follow-up does not lift an enabler the hold policy floored.
     */
    val enablersFirst: Boolean = false,
    /**
     * Credit a line that **puts a land in hand with the land drop unused** with playing that land
     * the same turn — the same follow-up credit [landDropUnlocksSpells] gives a land drop, chained
     * one step further back.
     *
     * 2026-10-16 AI self-play (2p game 03, turns 7 and 11): stuck on three lands with no land in
     * hand and a hand of four-to-six drops, the AI passed both main phases with Plainscycling
     * Noble Templar on offer. The search is one action deep, so the cycle was scored as "a Plains
     * in hand, a Templar gone" — and a land in hand is priced well below a business card — never as
     * the fourth land on the battlefield it becomes a moment later.
     *
     * With this on, `Strategist` looks at every non-land leaf in our own main phase that comes to
     * rest quietly (no pending decision, empty stack, same step, our priority) with a land in our
     * hand that was not there at the root, and simulates playing it. The land play is a follow-up
     * of that leaf, adjusted as its own decision would be; a leaf that stops on a decision (the
     * cycle's library search) has it answered with the AI's own choice first.
     */
    val fetchedLandDropFollowUp: Boolean = false,
    /**
     * Price a land in hand by the land drops the hand is actually waiting on, not by the next two
     * drops whatever the hand holds. Refines [surplusAwareLands]: a land past this turn's drop is a
     * whole card only while the lands before it fall short of the costliest spell in hand (or of a
     * developed four-land board); past that it is surplus, a tenth of a card. The next turn's drop
     * always counts. Own hand only — it reads the cards' mana values.
     *
     * Off the 2026-10-31 AI-vs-humans review: `b1a69afb` turn 7, three lands in play and Swamp,
     * Mountain and Apex Witchstalker in hand — its only spell — the AI basic-landcycled the 6/4 and
     * ended the game with two Swamps in hand. The leaf read the swap as card-neutral: a third land
     * in hand counted as a whole card, like the spell it replaced. #4113 floored that one cycle in
     * the Strategist; this prices the hand right instead, so every line that trades a spell or a
     * board for a land nothing needs — a modal fetch over a fight, a draw, a land returned to hand —
     * sees the same thing. Pinned by `SurplusLandsReadTheHandTest` (Bushwhack fetching a seventh
     * land over killing the opponent's only creature) and `FetchedLandDropFollowUpTest`'s
     * Witchstalker case. Needs [surplusAwareLands].
     */
    val surplusLandsReadTheHand: Boolean = false,
    /**
     * Credit a line that **returns one of our own permanents to our hand** with casting it again
     * the same turn, and aim such a self-bounce at the permanent whose recast is worth most.
     *
     * Reported from live games: Rescue Girl, First Responder ("{T}: Return another target
     * permanent you control to its owner's hand") kept returning the AI's own Island while
     * Mindseeker Oculus ("when this creature enters, empower Jace 4") sat beside it. The search is
     * one action deep, so target refinement scored each pick as "this permanent gone, its card in
     * hand" and chose whatever was cheapest to lose — an Island, or even a Jace token, which ceases
     * to exist in hand — never the enters trigger that recasting the Oculus buys.
     *
     * Two parts, one idea — a bounced permanent is worth what putting it back buys:
     *  - Target refinement scores a candidate as the better of its own leaf and the best replay of
     *    what it returned (a land played again, a permanent spell recast, heuristic targets).
     *  - `Strategist` adds the recast as a follow-up of the bouncing leaf, adjusted as its own
     *    decision would be — the credit [fetchedLandDropFollowUp] gives a returned land.
     *
     * Our own main phase only, from a quiet leaf where we still hold priority, and only for cards
     * that were on our battlefield before the line.
     */
    val recastBouncedPermanents: Boolean = false,
    /**
     * Price a line that **makes a card in our graveyard castable** — "target instant or sorcery card
     * in your graveyard gains flashback until end of turn" (Dralnu, Lich Lord; Flashback) — by the
     * cast it makes legal.
     *
     * The search is one action deep, and the grant alone is a permission the board evaluator gives no
     * weight to: the AI scored Dralnu's {T} as a tapped body and never used it, and nothing told it a
     * grant on a sorcery at the opponent's end step is spent on nothing. `Strategist` adds each cast
     * of a graveyard card the line granted flashback, harmonize or escape as a follow-up of the line, adjusted as its own
     * decision would be, and target refinement aims the grant where that cast is worth most. Where no
     * such cast is legal and affordable in the leaf, the line keeps its own score — below passing.
     */
    val castGrantedGraveyardCards: Boolean = false,
    /**
     * In our own precombat main, price a **pump that changes who attacks** by the attack it buys.
     *
     * PR #3211's known gap. [HoldPolicy] holds a combat trick out of the main phase and
     * `ExpiringGrantWindow` defers an activated pump to beginning of combat, but the engine AI
     * never stops in its own beginning of combat (`MeaningfulActionFilter` passes it
     * unconditionally, server-side and in `AIPlayer`'s fast path), and under
     * `expiringStatsNeedAFight` a pump on a creature not yet attacking is worth nothing to the leaf.
     * So a pump that would let a creature attack — a 2/2 turned 5/5 against an untapped 3/3 — was
     * never cast before the attack was chosen.
     *
     * Now, in precombat main, a combat trick, team pump or end-of-turn grant activation is asked of
     * the attack planner from both sides of the cast: when a creature it pumps is in the plan read
     * off the pumped board and not in the plan read off the current one, it scores as passing plus
     * the value the planner puts on the pumped attack over the unpumped one (each simulated through
     * combat with heuristic blocks and the crack-back priced). Everything else keeps the floors —
     * a pump on a creature that attacks anyway still waits for blocks, and a pump no attack uses is
     * still refused (#3211's fix). Needs [useCardIntent].
     */
    val precombatPumpsForThePlan: Boolean = false,
    /**
     * Hold **instant-speed deploys** for the opponent's turn, not just flash creatures whose every
     * tag happens to be inert.
     *
     * 2026-10-14 Reality Fracture draft logs, `LIVE`. Game `8522de5e` turn 8: Sphinx of False
     * Conclusions (Flash, Flying 4/2; "whenever this creature attacks, draw a card, then discard")
     * cast in our own precombat main with nothing else to do. Game `2e28f192` turn 6: Jace's
     * Machinations (instant: "activate Jace loyalty abilities at instant speed this turn", empower
     * Jace 8) cast in our own main, its Jace used at once and then attacked from 5 loyalty to 3.
     *
     * Two halves, one claim — a permanent arriving on our turn that cannot act before we untap is
     * worth more arriving on theirs:
     *  - [holdFlashPermanentsForAmbush]'s floor reads only the payoffs a card can cash in the turn it
     *    arrives (`CardIntent.arrivalTags`): an attack, block, damage or dies trigger, or a tap
     *    ability on a no-haste creature, no longer reads as "pays off before the ambush". The Sphinx
     *    was released by its attack-trigger loot.
     *  - An instant whose whole payoff is a token or a planeswalker's loyalty gets the same floor
     *    (`AmbushWindow.holdsInstantDeploy`), when what it leaves on the battlefield cannot act this
     *    turn: a no-haste creature, or a walker the spell also lets us use at instant speed.
     *
     * Both release on our own turn when holding would make the card fight another instant in hand
     * for the same mana on the opponent's turn — a flash body cast into otherwise idle mana keeps the
     * other instant up. Needs [useCardIntent].
     */
    val holdInstantSpeedDeploys: Boolean = false,
    /**
     * When the blocks still let lethal through, **stack chump blockers on a trampler** until it
     * stops spilling enough damage to kill us, and count double strike when adding up what gets
     * through.
     *
     * 2026-10-15 logs, `LIVE`. Game `359c26af` turn 19: at 9 life, facing Hortimancer 7/6, a 6/8
     * flying Angel and an 8/8 trampling Puppetbeast with ten untapped creatures (six 2/2 Cadets),
     * the AI blocked with two bodies and died to 7 trample + 6. The survival pass (rebuild the
     * blocks for damage prevented, adopted only when it brings incoming damage below life) gave
     * every attacker exactly one blocker, so the trampler kept spilling 8 − 4 and the plan stayed
     * lethal and was thrown away. Three Cadets behind the Puppetbeast soak six, and the AI lives.
     * Game `ee5a693b` turn 22 is the same shape: at 4 life against the same 8/8 trampler, one 1/1
     * Thopter blocked while the 2/4 Angel and 2/3 Pegasus stayed home.
     *
     * With this on, that pass keeps adding the spare blocker that soaks the most (any body against
     * deathtouch) to the trampler spilling the most, until we survive or nothing helps. The same
     * arithmetic also stops ignoring double strike: an unblocked double striker deals twice its
     * power, and a blocked double-striking trampler spills `2 × power − lethal to its blockers`.
     */
    val stackChumpsOnTramplers: Boolean = false,
    /**
     * Block with a **free gang block** before reaching for a trade: when no single blocker kills an
     * attacker and survives, two blockers that together kill it while neither can be killed by it
     * take the attacker for nothing.
     *
     * 2026-10-31 logs, `LIVE`. Game `a41c9386` turn 9: the AI swung Theorix Metamage (2/3) into
     * Marwyn, the Preserver (3/2) and two Greenhouse Propagators (2/3), every opposing land tapped.
     * The two Propagators double-blocked and killed it without a loss. The block heuristic — which
     * is also the opponent model the attack search simulates against — only ganged up on an
     * attacker after the trade pass, so it predicted Marwyn trading with the Metamage, and the
     * attack read as a fair trade or two free damage. Here it predicts the double block, which is
     * also what the AI itself now does as the defender.
     */
    val freeGangBlocks: Boolean = false,
    /**
     * Pay a **convoke** spell with mana first and tap creatures only for the shortfall, cheapest
     * creatures first.
     *
     * 2026-10-15 logs, `LIVE`. Game `ecbad62a` turn 14: Unexpected Assistance convoked with all
     * three of the AI's would-be blockers while lands sat untapped, and the next turn 11 damage came
     * in unblocked (16 → 5). Game `42518dd1` turn 19: Merrow Skyswimmer convoked with the whole team
     * precombat, and the AI then had nothing to attack with. The convoke payment was built greedily —
     * every offered creature tapped, up to the whole cost — before a land was looked at.
     *
     * With this on the payment starts from the full convoke assignment with the creatures ordered
     * cheapest first, then releases creatures most valuable first while the rest of the cost is
     * still payable from mana ([com.wingedsheep.engine.mechanics.mana.ManaSolver.canPay]), so a
     * spell the lands can pay taps no creature at all.
     */
    val convokeLandsFirst: Boolean = false,
    /**
     * Read a card choice by **whose card moves and which way** — not by the prompt's words. The
     * responder simulates choosing one option and watches where it goes: out of a hand into a
     * graveyard, exile or library is its owner's loss; into a hand or onto the battlefield is a
     * gain for whoever gets it. The cards are then valued from that player's side
     * ([CardSelectionValue]): an opponent's discard or exile takes the card most valuable to
     * *them* (with a spell's wait to cast discounted, since it reaches us either way), our own
     * takes our least valuable, and a choice that hands us cards takes as many as it may. Needs
     * [castabilityAwareCardSelection].
     *
     * 2026-10-15 logs, `LIVE`. Choosing from the opponent's hand ranked their cards as ours:
     * `383cddc3` T14 Solve for Disappointment discarded Lich's Relic (no black source) over Guiding
     * Hydra, cast for X=5 next turn; `3b0479cb` T9 Null Summoner exiled Greenhouse Propagator
     * over Craftwork Crusher; `8d62c942` T13 Klaw took one of three Murdock's Crusades — the card
     * *we* couldn't cast. Tinybones' "each opponent discards a card" prompts "Choose 1 card", so
     * the generic branch kept the best card, i.e. discarded it: `98be3ea5` T5 pitched the only
     * Plains of a two-land hand of three- to five-drops, `ca15647d` T5 the castable Danitha over
     * the uncastable Karn. And `d8d3a29c` T2 Seismic Sense (a labelled "up to one") declined the
     * Forest it showed on two lands.
     */
    val selectionSeesWhoseCards: Boolean = false,
    /**
     * "Its owner puts it on the top or bottom of their library": keep the card on top only when
     * it is worth at least an average draw from that library ([CardSelectionValue], as a card
     * drawn later). The simulation can't see library order, so the two options always tied and
     * the first — the top — won. Needs [castabilityAwareCardSelection].
     *
     * 2026-10-15 logs, `LIVE`. `98be3ea5` T7: Plan for All Outcomes on the AI's Yoshimaru while it
     * sat on two lands with five spells in hand; it chose the top, so its next draw was a two-drop instead of
     * a chance at a land.
     */
    val topOrBottomWeighsTheDraw: Boolean = false,
    /**
     * Scry and surveil dig for a land when the hand is short of one: with a spell in hand costing
     * more than the lands in play and in hand add up to, a looked-at card stays on top only when
     * it is worth at least an average draw from the library ([CardSelectionValue], as a card drawn
     * later) — the comparison [topOrBottomWeighsTheDraw] makes — instead of clearing the fixed
     * keep threshold [selectionCountsByValue] uses. Needs [selectionCountsByValue] and
     * [castabilityAwareCardSelection].
     *
     * Off the 2026-10-31 AI-vs-humans review: `e8c9a92d` turns 6 and 8, two lands in play, none in
     * hand and six spells waiting (a five-drop and a three-drop among them), Eye of Jace's upkeep
     * surveil kept a three-mana creature on top, then a second one; the third land came on turn 10.
     * Each spell, priced alone, cleared the threshold — the threshold never asked what a fresh draw,
     * half of them lands, was worth to that hand. A flooded hand is untouched (no spell is out of
     * reach, so the fixed threshold still mills the spare land). Pinned by `LookDigsForLandTest`.
     */
    val lookDigsForLand: Boolean = false,
    /**
     * Score an attack plan by the **race**: our next swing as well as theirs, each attack's defence
     * charged once, and the crack-back checked against the block the defender would rather not make.
     *
     * 2026-10-15 logs, `LIVE`. The AI sat still while ahead, then threw creatures away once behind.
     * `42518dd1` turn 17: 20–6 up, 6 power against one untapped 3/3 reach blocker, and it declared
     * no attack — sending everything costs a 2/2 flier and leaves the opponent on 2, facing a team
     * that kills them next turn, and it never attacked again. `c71b39d3` turn 24: at 1 life it
     * swung Skrull 4/4 beside a vigilant 4/7 flier, leaving one blocker against two attackers; the
     * plan read safe only because the simulated defender double-blocked the Skrull and so had no
     * crack-back left. The human took the eight and swung back for the win. Three terms of
     * [CombatAdvisor]'s attack evaluation were mis-shaped:
     *
     * - **Only their next swing was priced.** The crack-back charges what the opponent's next
     *   attack does to us; nothing charged or credited what *our* next attack does to them, and the
     *   evaluator's race term reads raw power, which saturates once power reaches their life — six
     *   power into one blocker on 6 life and four power on 2 read as the same "won" race. With this
     *   on, the plan is also credited with our follow-up: turns to kill them through every blocker
     *   they will have, chump blocks included, priced on the evaluator's own race scale
     *   ([com.wingedsheep.ai.engine.evaluation.ThreatAssessment.raceLeadValue]).
     * - **An attack paid for its defence twice.** The post-combat board was scored with the
     *   attackers tapped — a tapped discount and an untapped-only defence term — and then the
     *   crack-back charged the same missing blockers again as life. The board is now read as it
     *   stands at our next untap, so the crack-back is the only price of a tapped attacker; a
     *   vigilant or unblockable attacker was never charged it and costs nothing extra now either.
     * - **The defender was assumed to block.** When the predicted blocks cost the defender a
     *   creature, the plan is also scored with no blocks at all — the defender keeping its creatures
     *   for the swing back — and counts at the worse of the two.
     */
    val attacksReadTheRace: Boolean = false,
    /**
     * Read a **tax counter** ("counter target spell unless its controller pays {N}") against the
     * mana its target's caster has left — the caster's whole mana, read by the engine's own solver.
     *
     * 2026-10-15 logs, `LIVE`, game `2f830698`: the AI held two Divert Disasters ("unless its
     * controller pays {2}") from turn 9 to turn 21. On turns 13 and 15 the opponent cast Tannuk and
     * Nova Hellkite with exactly two mana left, and the AI had four Islands open: one Divert alone
     * gets paid, so the leaf scored each as a card spent for a Lander and passed — and never saw the
     * line where the first Divert drains their two mana and the second is a hard counter, because it
     * scores one cast at a time. On turn 21 it threw both at a Bombard cast off ten lands, and the
     * opponent paid both taxes.
     *
     * With this on, [com.wingedsheep.ai.engine.knowledge.CounterTax] stacks the taxes of the tax
     * counters in hand that our mana can still cast behind this one: when the caster can pay the
     * whole stack the counter is floored below passing (it cannot counter); when it can pay this tax
     * but not the stack, the cast is credited with the spell's worth on the board-value scale, so the
     * first counter of the line is cast and the second one's own leaf finishes it.
     */
    val taxCountersReadTheirMana: Boolean = false,
    /**
     * Refuse two more shapes of a payoff that provably lands on nothing — the cast and the
     * activation siblings of [refuseEmptyPayoffs].
     *
     * 2026-10-15 logs, `LIVE`:
     *
     * - **A permanent whose entry has nothing to target.** `cfe8d858` turn 5: Banishing Light cast
     *   into a human with no nonland permanent, so its exile trigger left the stack for want of a
     *   target and the enchantment did nothing all game — it was the AI's only answer to the
     *   Thrumming Hivepool that came down later. A noncreature permanent carries a board prior of its
     *   own, which is all the leaf saw. [com.wingedsheep.ai.engine.knowledge.TargetlessEntry] floors
     *   a noncreature, nonland permanent whose only abilities are a targeted entry trigger (and the
     *   linked-exile return that undoes it) when a required target slot has no legal target.
     * - **An Aura whose entry is gated on a creature it isn't cast onto.** Earthbind ("if enchanted
     *   creature has flying, …") cast on a non-flyer: the intervening-if is false on entry and the
     *   Aura does nothing. [com.wingedsheep.ai.engine.knowledge.UnmetAuraEntry] floors an Aura whose
     *   only abilities are entry triggers gated on the enchanted permanent, aimed at a creature that
     *   fails every gate.
     * - **An end-of-turn shrink with no fight to shrink.** `3f847e6d` turn 8: Proft, Sinister
     *   Mastermind discarded from hand in our own declare-attackers step after we declared no attack,
     *   to give an opposing 2/4 -3/-1 until end of turn. [com.wingedsheep.ai.engine.knowledge.ExpiringGrantWindow]
     *   now reads a fixed stat loss that kills nothing as a payoff [refuseUnspendableGrants]' floor can
     *   judge: refused when the creature it lands on can no longer attack or block this turn.
     * - **A combat restriction outside its window.** `2878b4bb` (2026-10-19) turns 20/22/24: Edifice
     *   of Authority's "target creature can't attack this turn" (plus a brick counter) spent in the
     *   AI's own main phase on the human's Reaper from the Abyss, which then attacked through the
     *   tapped Edifice. [com.wingedsheep.ai.engine.knowledge.ExpiringGrantWindow] refuses a
     *   this-turn can't-attack/can't-block where it restrains nothing — and, when the only other
     *   payoff is a counter on a source that taps, where activating now keeps it tapped through the
     *   window that matters.
     * - **An end-of-combat sweep over blocks that won't happen.** 2026-10-25 playtest, turn 27:
     *   Glyph of Doom cast on our own Wall in our own precombat main, where the Wall can't block.
     *   [com.wingedsheep.ai.engine.knowledge.IdleBlockWatcher] floors a spell whose only effect is an
     *   end-of-combat sweep over what its target blocked this turn, when that creature has blocked
     *   nothing and can't block before the sweep fires.
     * - **Borrowed spell mana with no spell to spend it on.** Same playtest, turn 26: Piracy cast
     *   holding only counterspells, with nothing to counter.
     *   [com.wingedsheep.ai.engine.knowledge.UnspendableManaGrant] floors a spell whose only effect is
     *   an until-end-of-turn, spells-only "tap permanents you don't control for mana" grant when the
     *   position it resolves to offers no affordable spell with fillable targets.
     */
    val refuseWastedPayoffs: Boolean = false,
    /**
     * Press a winning position instead of sitting on it: who is the beatdown is read off the board
     * ([BoardRole]), and the side that is ahead is credited for the damage an attack deals.
     *
     * The user report: "sometimes it just sits there, giving the player the opportunity to grow in
     * strength again." Four Grizzly Bears facing one Hill Giant, both players on 20, and the AI
     * declares no attack: sending all four loses a Bear to the Giant's block and deals six, and the
     * leaf scored that 13.4 against 13.8 for passing. The cause is that a one-ply leaf has no clock.
     * The attack leaf and the pass leaf sit at the same moment, so the turn a pass hands the
     * opponent — a draw step toward the answer — is free in both, and the attack's six damage is
     * priced on [com.wingedsheep.ai.engine.evaluation.LifeDifferential]'s defender's curve, half a
     * point each above 15. Bad trades that a dominant board makes to push damage never paid.
     *
     * With this on, [CombatAdvisor]'s attack score adds the damage dealt as the share of the
     * opponent's life it removes — urgency already cashed — on the evaluator's race scale, times the
     * dominance of the board the combat leaves: resources share (creatures plus cards in hand) and
     * race lead, averaged, in `[-1, 1]`. It is continuous — no threshold for "ahead" — it is zero
     * whenever the remaining board does not dominate, so the side that is behind attacks exactly
     * as before, and a trade that gives the lead away earns nothing. A plan whose crack-back is
     * lethal gets no credit at all. Local search also starts from the all-in plan, which its
     * one-attacker climb cannot reach when every single attacker alone is a bad attack.
     */
    val pressWhenAhead: Boolean = false,
    /**
     * Expect the opponent to use what its board can do in a fight. Every combat [CombatAdvisor]
     * simulates — each attack plan it weighs, each block it tries — gives the opponents their
     * windows (after attackers are declared, after blockers are) and lets them use the activated
     * abilities their permanents can afford when that wins them the fight: a team pump, a pinger,
     * a first-strike or deathtouch granter, a regeneration shield, a token blocker.
     * [com.wingedsheep.ai.engine.CombatResponses] does the playing; the abilities are the
     * engine's own legal actions, so mana, tap costs, summoning sickness and once-per-turn limits
     * bound them, and an ability that would be possible but bad for them is not assumed.
     *
     * The shape it closes: a 3/3 sent into a 2/2 beside a Leonin Sun Standard and four open
     * Plains, scored as if the Bears could never be 4/4 — and its mirror, a 3/3 blocking a 2/2
     * whose controller holds the same pump.
     */
    val anticipateCombatResponses: Boolean = false,
    /**
     * Expect the opponent to answer a spell aimed at its permanents with what its board can do.
     * A candidate that targets an opponent's permanents is scored with that opponent given
     * priority while it is on the stack, offered the activated abilities its permanents can afford
     * that save a target the spell would remove — a hexproof or indestructible granter, a
     * regeneration shield — and taking the one that leaves the AI worst off when it beats letting
     * the spell resolve. [com.wingedsheep.ai.engine.TargetResponses] does the playing;
     * it is [anticipateCombatResponses]' counterpart on the stack.
     *
     * Off game `74644ce0` turn 16 (2026-11-04, Reality Fracture draft): Prophesied End at Kiora of
     * Fire and Ashes with Liliana the Faultless untapped beside it — Kiora got hexproof, the spell
     * fizzled. With this on the removal goes at Liliana, which cannot protect itself.
     */
    val anticipateTargetResponses: Boolean = false,
    /**
     * Hold an end-of-turn **lifelink** grant until blockers are declared, on either side's turn.
     *
     * 2026-10-19 logs, `LIVE` — Hardened Academic (`Discard a card: This creature gains lifelink
     * until end of turn`):
     *
     * - `37ad54e6` turn 9: the opponent declares two attackers, the AI pitches Ancestral Anger for
     *   lifelink in that declare-attackers step, then declares no blocks.
     * - `f17ff187` turn 3: the AI attacks an empty board at 20 life and pitches a card for lifelink
     *   before blocks; two life for a card.
     *
     * [holdExpiringGrantsForCombat]'s deferral releases at the last window that can still change a
     * *declaration* — their declare-attackers step, our beginning of combat — because evasion,
     * pumps, deathtouch and first strike all change who can block or who survives, and the combat
     * planners read the board as it stands. Lifelink changes neither: it only adds life to damage
     * the creature deals. So the window after blockers are declared is strictly better for it — the
     * blocker is known to be blocking, and on our turn the simulation carries the line through
     * combat damage and prices the life actually gained rather than a keyword on the board.
     * [com.wingedsheep.ai.engine.knowledge.ExpiringGrantWindow] extends the deferral through the
     * declare-attackers step for a grant whose every payoff is lifelink; from there
     * [refuseUnspendableGrants] refuses it on a creature that did not block.
     *
     * Live game report, 2026-12-02 — the same card, three more ways through:
     *
     * - The hold stood down for an opposing trigger on the stack and for lethal against us, like
     *   every other grant's. Lifelink answers neither, so before blocks its only release is an
     *   opposing spell or ability aimed at the creature itself (a fight).
     * - After blocks, a card discarded for it at a healthy life total: turn 3, unblocked at 20
     *   life, Terror of the Peaks pitched from a four-card hand for two life. The leaf counts
     *   cards without reading them, so above 15 life a self-grant on a creature of two power or
     *   less is refused unless the hand is full, floods with land, or we face lethal.
     */
    val lifelinkWaitsForBlocks: Boolean = false,
    /**
     * Hold a creature's "{T}: put a counter on this creature" until the tap costs nothing: an
     * opponent's turn, after blockers, with our own turn next.
     *
     * Player report (2026-10-23): the engine AI kept tapping Clockwork Hydra ("{T}: Put a +1/+1
     * counter on this creature") in its own precombat main and in the opponent's precombat main,
     * so a 5/5 that grew every turn never attacked and never blocked. The leaf prices a counter and
     * has no term for the attack or block the tap gave up. Activated at the opponent's end step
     * instead, the counter arrives before our next turn and the creature untaps with it, so waiting
     * gives up nothing but a turn of the counter on a creature that could not have used it. See
     * [com.wingedsheep.ai.engine.knowledge.SelfTapGrowthWindow]. Pinned by `SelfTapGrowthWindowTest`.
     */
    val tapToGrowAtTheirEndStep: Boolean = false,
    /**
     * Hold a creature's "{T}: deal N damage to each opponent" (Lightning-Rig Crew) until the tap
     * costs nothing: an opponent's turn, after blockers, with our own turn next — unless the damage
     * kills an opponent now.
     *
     * Production game `3d30821e` turn 15: at 2 life facing a 6/5 lifelinker, the AI tapped
     * Lightning-Rig Crew — its only untapped creature, kept home as a chump blocker — to ping a
     * player on 31, and died to the swing back. See
     * [com.wingedsheep.ai.engine.knowledge.SelfTapPingWindow]. Pinned by `SelfTapPingWindowTest`.
     */
    val tapToPingAtTheirEndStep: Boolean = false,
    /**
     * Attack with a vigilant creature before tapping it to destroy a creature.
     *
     * Possessed Nomad (4/4 vigilance at threshold, "{2}{B}, {T}: Destroy target white creature")
     * facing a lone 2/2 destroyed it in the precombat main phase and so stayed home, giving up the
     * attack its vigilance makes free: once it is attacking, the same mana and the same tap still
     * destroy the creature. Held only where the attack is safe and waiting gives up nothing. See
     * [com.wingedsheep.ai.engine.knowledge.VigilantTapWindow]. Pinned by `TormentPossessedAiTest`.
     */
    val vigilantTapRemovalAttacksFirst: Boolean = false,
    /**
     * In a pod, make a lethal attack with only what the kill needs and keep the rest home for the
     * opponents still at the table.
     *
     * Off a 4-player AI-vs-AI playtest (2026-10-25, game 01): turn 38, Seat1 sent all six attackers
     * at a seat on 2 life with no flying blockers, when two Drakes or the Griffin alone were enough;
     * turn 40, the next seat swung 21 power into the tapped-out board and Seat1 died at −7. When
     * [CombatSeed]'s lethal check passes, the alpha strike is returned without local search or
     * crack-back pricing — right in 1v1, where the game ends, wrong while another opponent lives.
     *
     * With this on and more than one opponent left, the lethal seed is shrunk to a minimal subset
     * aimed at the dying seat ([CombatSeed.minimalLethal]): only attackers that would be home to
     * block next turn (able to block, no vigilance) are dropped, non-evasive and high-toughness
     * first, and only while the rest is still lethal with any one attacker answered — a removal
     * spell or flash blocker must not save the dying seat (plain lethal when the full attack lacks
     * that margin). Mandatory, vigilant and can't-block attackers stay. 1v1 is untouched. Pinned by `MinimalLethalInPodsTest`.
     */
    val minimalLethalInPods: Boolean = false,
    /**
     * In a pod, aim the attack at a seat it can kill, else at the opponent whose board threatens
     * the table most (total power of creatures that can attack), with the lowest life total only
     * breaking ties — instead of always at the lowest life total ([CombatSeed.primaryDefender]).
     *
     * Off the 2026-10-31 AI-vs-humans review: in three 4-player Commander games (47b94d02,
     * c92b4495, 8743af0c) every AI seat chased whichever AI opponent was lowest, the human with the
     * runaway board (an 8/8 Animar and three more creatures against a 7-power and an empty board)
     * was attacked zero times, and the AIs finished each other off while the human sat at 38+ life.
     * A kill is still taken first, so "finish off the opponent you can kill" is unchanged; 1v1 is
     * untouched. Pinned by `MultiplayerAttackDefenderThreatTest`.
     */
    val threatAwareDefender: Boolean = false,
    /**
     * A creature stolen until end of turn ("Threaten" — Involuntary Employment, Sibling Rivalry)
     * is worth the attack it makes and nothing more: it goes home at cleanup.
     *
     * Off the 2026-10-31 AI-vs-humans review: `380b3fe6` turn 16, Involuntary Employment on the
     * opponent's Lathril (untapped, hasty, menace) with the opponent on 8, then no attack;
     * `f8b2915e` turns 7 and 9, Sibling Rivalry on the opposing Amalia — paying 3 life to ward
     * each time — then no attack. The attack planner scored the board after combat with the
     * borrowed creature still ours: a blocker for the crack-back, and an asset lost if it died.
     *
     * With this on, [CombatAdvisor] scores every plan with until-end-of-turn control changes
     * ended, so a borrowed creature attacks for free; and
     * [com.wingedsheep.ai.engine.knowledge.ExpiringGrantWindow] refuses the steal itself once the
     * turn has no fight left for the creature (after the last combat damage, with no sacrifice
     * outlet of ours in play). Pinned by `TemporaryControlAttackTest`.
     */
    val borrowedCreaturesGoHome: Boolean = false,
    /**
     * Cast a ban on an opponent's spells ([com.wingedsheep.ai.engine.knowledge.IntentTag.CAST_BAN])
     * where it denies them a whole turn of casting
     * ([com.wingedsheep.ai.engine.knowledge.CastBanWindow]): Silence in their upkeep, Sphinx's
     * Decree with mana nothing else wants.
     *
     * The ban moves no permanent, so the leaf scored every cast of one as a card thrown away and the
     * AI never cast Silence or Sphinx's Decree at all. With this on, `Strategist` refunds the hand
     * charge of a ban cast in that window (measured with the evaluator, as
     * [permanentCastIsNotCardLoss]'s refund is), and [com.wingedsheep.ai.engine.knowledge.HoldPolicy]
     * adds its window reward on top — for a sorcery-speed ban only when nothing else beats passing.
     * Pinned by `CastBanReadingAiTest`. Unmeasured in the arena: no set the arena drafts plays
     * enough bans to move a win rate.
     */
    val castBansDenyTheirTurn: Boolean = false,
    /**
     * Cast a forced attack on an opponent's creatures
     * ([com.wingedsheep.ai.engine.knowledge.IntentTag.FORCED_ATTACK]) on their turn, before they
     * attack ([com.wingedsheep.ai.engine.knowledge.ForcedAttackWindow]): Imaginary Threats in their
     * precombat main phase.
     *
     * "Attack this turn if able" moves no permanent, so the leaf scored every cast as a card thrown
     * away, and nothing told the AI that on its own turn the requirement binds no attack at all. With
     * this on, `Strategist` refunds the hand charge of a forced attack cast in that window (as it does
     * for [castBansDenyTheirTurn]) and [com.wingedsheep.ai.engine.knowledge.HoldPolicy] adds its window
     * reward. Pinned by `ForcedAttackReadingAiTest`. Unmeasured in the arena: too few cards force
     * attacks to move a win rate.
     */
    val forcedAttacksOnTheirTurn: Boolean = false,
    /**
     * Hold a free-`{X}` spell while our mana is still growing into a bigger X, instead of casting it
     * the first turn it is affordable.
     *
     * The 2026-11-02 user report: Ajani's Anguish "cast as soon as it can". A one-ply leaf weighs an
     * X=1 cast against passing, never against the same card two land drops later for X=3, and an X
     * spell's mana value in hand counts X as zero, so [holdRemovalForBetterTargets]' bar never rises
     * either. With this on, [com.wingedsheep.ai.engine.knowledge.XPatience] charges the cast for the
     * X it gives up, on [com.wingedsheep.ai.engine.knowledge.Patience]'s releases. Pinned by
     * `XSpellPatienceTest`.
     */
    val holdXSpellsForBiggerX: Boolean = false,
    /**
     * An Aura on the wrong side of the table for its controller — a curse on their own permanent, a
     * gift on an opponent's — is no asset
     * ([com.wingedsheep.ai.engine.evaluation.CreatureValuation.misaimedAurasAreNoAsset]).
     *
     * The 2026-12-01 user report: facing only Amalia Benavides Aguirre (ward — pay 3 life), the AI
     * cast Stay Hidden, Stay Silent on its own Spyglass Siren. A mandatory enchant slot keeps every
     * legal host for the simulation to weigh, and the evaluator priced the attached Aura at its
     * "repeatable removal" prior whichever creature it locked — a 4-point gain for tapping down our
     * own flier. Pinned by `LockAuraWithHostTuckPolarityAiTest`. Unmeasured in the arena.
     */
    val misaimedAurasAreNoAsset: Boolean = false,
    /**
     * Keep a seven-card opening hand of 2–5 lands only when it can cast something in its colours —
     * and, with exactly two lands, only when it has early plays off those two lands (see
     * [OpeningHandReader]). Without it the engine AI kept any 2–5-lander, whatever its curve.
     *
     * Off the 2026-10-31 AI-vs-humans review: `088bcff0` kept two lands with five spells costing
     * 3–6 and sat on three lands until turn 11; `844df659` kept Swamp, Forest and five spells of mana
     * value 3+ on the draw and was mana-screwed. Six-card and smaller keeps, Momir Basic, and the
     * forced keep after two mulligans are untouched. Read by
     * [EngineAiPlayerController.decideMulligan] (the arena skips mulligans, so it has no arena
     * variant). Pinned by `EngineAiMulliganCurveTest`.
     */
    val curveAwareMulligan: Boolean = false,
    /**
     * Read a blocker whose block trigger destroys the attacker it blocks as a killer, the way
     * deathtouch is read.
     *
     * Off a 4-player AI-vs-AI playtest (2026-10-25, game 01, turn 29): a hexproof 6/5 Leviathan
     * token attacked alone into an untapped Alaborn Zealot ("When this creature blocks a creature,
     * destroy both creatures") and traded for the 1/1. The attack evaluator predicts the defender's
     * blocks with the stats-and-keywords block heuristic, which saw a 1/1 in front of a 6/5 as a
     * chump it would never make — so the Zealot block was never simulated and the trigger never
     * priced. With this on, the heuristic reads the untargeted self-blocks destroy-the-blocked
     * trigger ([com.wingedsheep.ai.engine.knowledge.BlockTriggerRemoval]) as a kill that first
     * strike cannot stop, and a trade when it destroys the blocker too. Pinned by
     * `BlockTriggersKillTest`.
     */
    val blockTriggersKill: Boolean = false,
    /**
     * Read an attack plan's crack-back as the swing back can really come: our idle blockers gang up
     * on a trampler, and the opponent's visible activated abilities are played out.
     *
     * 2026-10-31 review of games against people, game `39e8aac6` turn 29: at 3 life the AI sent its
     * unblockable chip attackers at an opponent on 15, facing a 7/7 trampler, a 2/2, and Living
     * Library ("{6}, Sacrifice this creature: shuffle target creature an opponent controls into its
     * library") beside nine lands that untap. The estimate let one blocker meet the trampler however
     * many stood idle, so staying home read as lethal too and the attack won on board score; and it
     * read creatures only, so the Library was invisible. The opponent shuffled a blocker away and
     * the trampler dealt exactly 3.
     *
     * With this on, the attack scorer's crack-back stacks idle blockers on tramplers
     * ([CombatMath.calculateDamageThroughOptimalBlocking]'s `stackOnTramplers`), and when that
     * crack-back leaves us alive, plays out each activated ability the opponent's permanents can
     * afford on their turn (their permanents untapped) that can change a fight — removal, a pump,
     * damage to a creature — once, on the creatures it can hit, re-estimating the swing back on what
     * it leaves ([com.wingedsheep.ai.engine.CrackBackStress]). A plan one such answer makes lethal
     * is priced as lethal; a merely bigger crack-back is not charged, so the opponent's options
     * never hold back an attack that doesn't put our life on the line. Visible information only:
     * nothing in the opponent's hand is assumed. Blocks and the danger check are unchanged. Pinned
     * by `AttacksReadTheRaceTest`; `just arena live-without-crackback-stress live 300` prices it.
     */
    val stressCrackBack: Boolean = false,
    /**
     * Score an attack plan's aftermath as **cleanup leaves it** (CR 514.2): this combat's marked
     * damage gone and every "until end of turn" effect ended — the board the crack-back actually
     * meets.
     *
     * Found by `CombatTradePropertyTest`: at 12 life, with Pensive Minotaur, Savannah Lions and
     * Trained Armodon facing Spined Wurm and two Hill Giants, `LIVE` attacked with the Lions alone.
     * A Hill Giant blocks it and kills it for free. But the post-combat board still showed two
     * damage on that Giant, so the crack-back estimate let the Minotaur "kill" it, and the swing
     * back read three points smaller than the one facing a board that still had the Lions. Losing a
     * creature for nothing outscored not attacking by four points. In 450 random boards the
     * defender could eat every attacker for free in 12 of the attacks `LIVE` declared.
     *
     * The until-end-of-turn half is from a logged game (`80bb6b97`, turn 18): at 4 life, Tragic
     * Banshee's entry gave Lightshell Duo −1/−1 until end of turn, and the crack-back read the
     * Duo as a 2/3. Against its real 3/4 the swing back was lethal; `LIVE` attacked with two of its
     * three creatures for five non-lethal damage and died on the next turn.
     */
    val crackBackAfterCleanup: Boolean = false,
    /**
     * Two corrections to the block heuristic — which is both the seed of the AI's own blocks and
     * the opponent model every attack plan is simulated against:
     *
     * - **One-on-one blocks are played out step by step** ([CombatMath.duel]). The heuristic counted
     *   any blocker in front of deathtouch as dead, though a first striker that kills the attacker
     *   takes nothing back, and counted a double striker's power once. So a Youthful Knight was
     *   never seen eating Typhoid Rats for free — `LIVE` attacked the Rats into it, and left the
     *   free kill on the table as the defender — and a Wind Drake looked like it survived a Raging
     *   Redcap, so the opponent model traded the Drake instead of eating the Redcap with Colossal
     *   Dreadmaw (`CombatTradePropertyTest`).
     * - **The attacker chooses which gang blockers die.** A gang block's cost was the blockers a
     *   toughness-ascending walk reaches — the most blockers, not the most valuable. A 3/3 blocked
     *   by a 1/1 and a 3/3 was priced at the 1/1, though the attacker puts all three damage on
     *   the 3/3. Now it is the most valuable set the attacker's power can kill (CR 510.1c).
     */
    val soundBlockMath: Boolean = false,
    /**
     * Blocking local search also tries **swapping the creature that makes a block** for an idle
     * one. It could remove a block, add one or move one to another attacker, but never ask
     * whether a cheaper body does the same job, so the seed's choice of blocker was final. At 17
     * life with Trained Armodon and Giant Spider facing Typhoid Rats, `LIVE` blocked with the
     * Spider — the heuristic's trade value does not count reach — and the search could not
     * compare it to the Armodon (`CombatTradePropertyTest`).
     */
    val blockSearchTriesSwaps: Boolean = false,
    /**
     * Combat reads a creature a pending delayed trigger takes off the battlefield later this turn
     * ([LeavesThisTurn]) as already gone once its fight is over: the token copy "sacrifice it at
     * the beginning of the next end step", a Mobilize warrior, a Sneak Attack creature. Killing
     * one is worth nothing, losing one costs nothing, and it is no blocker for the crack-back.
     *
     * 2026-11 AI-vs-humans report: a human attacked with a 5/6 token copy from Gray and Adira,
     * Forever Joined, due to be sacrificed at the end step. The block heuristic priced the token
     * at its full trade value and the search scored its death as a creature removed, so the AI
     * quadruple-blocked it with a 3/1, 2/1, 2/4 and 2/3 and lost creatures to kill a token that
     * was leaving anyway. Now it takes the damage, or chumps when the life is needed.
     */
    val departuresAreGone: Boolean = false,
    /**
     * Raise [holdRemovalForBetterTargets]' bar for the creatures the opponent has **not drawn yet**,
     * read off their decklist ([com.wingedsheep.ai.engine.knowledge.UnseenThreats]). Live games
     * hand the engine AI every opponent's registered decklist — a deliberate decision — through
     * [com.wingedsheep.ai.engine.hidden.OpponentKnowledge]; without one this reads nothing.
     *
     * 2026-11-02 review of games against people, game `7988f9c0` turn 7: the AI exiled a 2/3
     * Greenhouse Propagator with its only Refute Destiny, from a deck holding Ruric Thar, two
     * Titanbones and Hexhaven Invigorator — and the opponent's hand already held a Titanbones and
     * Ruric Thar. The bar now weighs the clearly better creatures still unseen, how few one-card
     * answers we hold against them, and the chance they arrive within a few draws; every release in
     * `Patience.factorFor` still applies. Pinned by `RemovalForUnseenThreatsTest`.
     */
    val holdRemovalForUnseenThreats: Boolean = false,
    /** Non-null profiles may only be selected automatically for this set. Arena selection stays explicit. */
    val restrictedToSet: String? = null,
) {
    companion object {
        /**
         * The frozen reference opponent: greedy 1-ply, default weights, no card advisors.
         * Pinned as of Phase 1 (2026-07-27). **Do not change this.**
         */
        val LEGACY_V0 = AiProfile(id = "v0")

        /**
         * What `AIPlayer.create(registry, playerId)` builds today. Identical to [LEGACY_V0] right
         * now — it diverges as later phases turn features on, and the gap between the two is
         * exactly what the arena measures.
         */
        val CURRENT = AiProfile(id = "current")

        /**
         * What a player faced in a real game **up to 2026-08-07**, when
         * [PRODUCTION_CANDIDATE_TUNED] replaced it in [EngineAiPlayerController].
         *
         * Kept, unchanged, as the baseline every promotion is measured against — the same job
         * [LEGACY_V0] does for the plan's phases, one level up. A candidate has to beat *this*,
         * not `v0`, because `v0` carries neither the card advisors nor `CardIntent` that shipped
         * long ago. It is still what `PuzzleSuiteTest` runs, so `KNOWN_FAILURES` keeps describing
         * a fixed agent rather than drifting with whatever is live.
         */
        val PRODUCTION = AiProfile(
            id = "production",
            advisorModules = listOf(BloomburrowAdvisorModule(), OnslaughtAdvisorModule()),
            useCardIntent = true,
        )

        /**
         * What [PRODUCTION] would become if Phases 4, 7 and 8 were switched on for real players:
         * the shipped card advisors and `CardIntent`, plus the meaningful-action filter, the
         * four-tier budget, the rollout evaluator and fair play. The arena agent
         * `production-candidate`.
         *
         * **This is the only profile that answers the promotion question**, and until it existed
         * nothing did. Every number the plan publishes is quoted against [LEGACY_V0], which carries
         * neither advisors nor `CardIntent` — so "the rollouts are worth +6%" is a statement about
         * an agent nobody plays against. The gate is `just arena production production-candidate`;
         * the compounding check is `just arena v0 production-candidate`.
         *
         * [TieredBudgetPolicy] is not optional here, unlike in the phase-isolating profiles.
         * [LegacyBudgetPolicy] has no global deadline, so rollouts under it are a search a real
         * player waits on with nothing to stop it — acceptable in an arena that spends its budget
         * as a simulation count, not in a session with a human on the other end.
         */
        val PRODUCTION_CANDIDATE = PRODUCTION.copy(
            id = "production-candidate",
            useMeaningfulFilter = true,
            budgetPolicy = TieredBudgetPolicy(),
            rollouts = RolloutSettings.DEFAULT,
            determinizeHiddenInformation = true,
        )

        /**
         * The two targeted fixes for the suite's remaining failures, without rollouts:
         * the combat-damage horizon and the concave hand curve, on top of what already ships.
         *
         * Between them they aimed at four of `PuzzleSuiteTest.KNOWN_FAILURES` — `instants-05` and
         * `activate-05` from the horizon (both have since left that set), `sequencing-02` and
         * `noncreature-02` from the curve — and they cost essentially nothing: one extra step of
         * simulation inside combat, and a different constant. That makes this the control that says
         * whether [PRODUCTION_CANDIDATE]'s rollouts are still paying for themselves once the cheap
         * fixes are in, rather than being credited for what a constant would have bought.
         */
        val PRODUCTION_TUNED = PRODUCTION.copy(
            id = "production-tuned",
            useMeaningfulFilter = true,
            budgetPolicy = TieredBudgetPolicy(),
            evalWeightsId = "concave-hand",
            resolveThroughCombatDamage = true,
        )

        /**
         * Attribution controls for [PRODUCTION_TUNED], which moves four things at once. Each of
         * these moves exactly one, so a puzzle that changes can be blamed on something.
         */
        val PRODUCTION_HORIZON = PRODUCTION.copy(
            id = "production-horizon",
            resolveThroughCombatDamage = true,
        )
        val PRODUCTION_CONCAVE = PRODUCTION.copy(
            id = "production-concave",
            evalWeightsId = "concave-hand",
        )

        /** The same curve fix at half strength: empty hand at −2.0 rather than −1.0. */
        val PRODUCTION_CONCAVE_2 = PRODUCTION.copy(
            id = "production-concave-2",
            evalWeightsId = "concave-hand-2",
        )

        /** The crack-back pricing on its own, so `race-03` moving can be attributed to it. */
        val PRODUCTION_CRACKBACK = PRODUCTION.copy(
            id = "production-crackback",
            priceCrackBackAsLife = true,
        )

        /** The land-drop accounting on its own, so `sequencing-02` moving can be attributed to it. */
        val PRODUCTION_LANDDROP = PRODUCTION.copy(
            id = "production-landdrop",
            landDropIsNotCardLoss = true,
        )

        /** All three targeted fixes. The best the suite can be pushed to without curve-fitting. */
        val PRODUCTION_TARGETED = PRODUCTION.copy(
            id = "production-targeted",
            evalWeightsId = "concave-hand-2",
            resolveThroughCombatDamage = true,
            priceCrackBackAsLife = true,
        )

        /** Horizon plus each curve value, to pick the pair that costs nothing. */
        val PRODUCTION_HORIZON_CONCAVE = PRODUCTION.copy(
            id = "production-horizon-concave",
            evalWeightsId = "concave-hand",
            resolveThroughCombatDamage = true,
        )
        val PRODUCTION_HORIZON_CONCAVE_2 = PRODUCTION.copy(
            id = "production-horizon-concave-2",
            evalWeightsId = "concave-hand-2",
            resolveThroughCombatDamage = true,
        )

        /**
         * What a player faced in a real game **from 2026-08-07 until 2026-08-08**, when
         * [PRODUCTION_CANDIDATE_LANDDROP] replaced it in [EngineAiPlayerController]. Kept unchanged
         * as the baseline that promotion was measured against — the same job [PRODUCTION] does for
         * this one.
         *
         * [PRODUCTION_CANDIDATE] with the two cheap fixes on top. The two scoreboards turned out
         * to measure nearly orthogonal things, which is why this is a combination rather than a
         * choice. The rollouts win the arena (**+7.3%** against `production` over 300 paired
         * games) and *cost* four puzzles; the combat-damage horizon and the concave hand curve win
         * three puzzles and are arena-neutral (49.7%, CI [48.7%, 50.7%]). Neither result argues
         * against the other, so this takes both — measured together at **+6.7%**
         * (`production` 43.3%, CI [39.3%, 47.0%]) and 60/66 on the suite, level with `production`.
         *
         * `concave-hand-2` rather than `concave-hand`: −1.0 also closes `sequencing-02`, but it
         * starts spending the last Counterspell on a 2/2 with seven lands open, and `respond-02`
         * is the negative control that exists to catch exactly that.
         *
         * The id stays `production-candidate-tuned` after promotion on purpose — every arena
         * report and CSV row already published under that name refers to this exact agent, and
         * renaming it to match its new status would break that.
         */
        val PRODUCTION_CANDIDATE_TUNED = PRODUCTION_CANDIDATE.copy(
            id = "production-candidate-tuned",
            evalWeightsId = "concave-hand-2",
            resolveThroughCombatDamage = true,
        )

        /**
         * What a player faced in a real game **from 2026-08-08 until 2026-08-09**, when
         * [PRODUCTION_CANDIDATE_LANDSEQ] replaced it in [EngineAiPlayerController]. Kept unchanged
         * as the baseline that promotion was measured against.
         *
         * [PRODUCTION_CANDIDATE_TUNED] plus [landDropIsNotCardLoss] — the agent that finally makes
         * its land drop. Promoted on the same bar the two fixes above it were: **arena-neutral and
         * a puzzle ahead**. 300 paired games against `production-candidate-tuned` measured 49.0%,
         * CI [46.3%, 51.3%], 300/300 completed, 0 illegal actions; the accounting on its own
         * (`production` vs `production-landdrop`, 400 games) 49.5%, CI [46.8%, 52.3%]. On the
         * 66-puzzle suite it closes `sequencing-02` — the only puzzle every profile before it
         * failed — and moves no other verdict, for the live pair and for `production` alike.
         *
         * A new id rather than a flag flipped on the live profile, for the reason
         * [PRODUCTION_CANDIDATE_TUNED]'s own KDoc gives: every arena report already published under
         * that name refers to that exact agent, and the baseline a promotion is measured against
         * cannot be the thing being promoted.
         */
        val PRODUCTION_CANDIDATE_LANDDROP = PRODUCTION_CANDIDATE_TUNED.copy(
            id = "production-candidate-landdrop",
            landDropIsNotCardLoss = true,
        )

        /**
         * [sequenceLandsByUsableMana] alone on top of [PRODUCTION], so a puzzle or an arena point
         * that moves is attributable to it and nothing else — the same isolation
         * [PRODUCTION_LANDDROP] gives the land-drop accounting.
         */
        val PRODUCTION_LANDSEQ = PRODUCTION.copy(
            id = "production-landseq",
            sequenceLandsByUsableMana = true,
        )

        /**
         * What a player faced in a real game **on 2026-08-09**, until
         * [PRODUCTION_CANDIDATE_TRICKWINDOW] replaced it in [EngineAiPlayerController]. Kept
         * unchanged as the baseline that promotion was measured against.
         *
         * [PRODUCTION_CANDIDATE_LANDDROP] plus [sequenceLandsByUsableMana] — the agent that plays its
         * lands in the right order. Promoted on the same bar the three fixes above it were,
         * **arena-neutral and a puzzle ahead** — but on *one* of the two arena runs that bar usually
         * gets, so read the next paragraph before quoting it. The term isolated on `production`
         * (`just arena production production-landseq 300`) measured 49.7%, CI [46.7%, 53.0%],
         * 149W-151L, 300/300 completed, 0 illegal actions: parity, which is the pass condition.
         * `production-candidate-landdrop` vs `production-candidate-landseq` — the same measurement
         * with rollouts on both seats — was still running when this was promoted. **If it comes back
         * below parity, revert the two call sites** ([EngineAiPlayerController] and
         * [AiProfileSelector]'s fallback) rather than the term: the flag is off for every other
         * profile, so backing the promotion out costs nothing and loses no measurement.
         *
         * On the 80-puzzle suite it closes `sequencing-07` and moves no other verdict, taking
         * `sequencing` to 8/8. Isolated on top of `production` (`production-landseq`) the same term
         * closes `sequencing-07` *and* `noncreature-02` — the Disenchant that missed by 0.40 — for
         * the reason its own KDoc predicted it could not be fixed by tuning: refunding idle mana
         * removes a standing charge against tapping out, rather than inflating the anthem prior.
         * That column measured 49.7%, CI [46.7%, 53.0%], 300/300 completed, 0 illegal actions.
         */
        val PRODUCTION_CANDIDATE_LANDSEQ = PRODUCTION_CANDIDATE_LANDDROP.copy(
            id = "production-candidate-landseq",
            sequenceLandsByUsableMana = true,
        )

        /**
         * [combatTricksWaitForBlocks] alone on top of [PRODUCTION], so a puzzle that moves is
         * attributable to it — the same isolation [PRODUCTION_LANDSEQ] gives land sequencing.
         *
         * Only *half* the pair is expressible here, and that is not an oversight:
         * [PRODUCTION] runs on [LegacyBudgetPolicy], which has no tiers, so
         * [com.wingedsheep.ai.engine.budget.TieredBudgetPolicy.preDamageCombatIsNormal] is a
         * no-op on it and its own attribution column would be empty. The budget half only exists on
         * an agent that tiers its search, which is why its isolation is
         * [PRODUCTION_CANDIDATE_TRICKWINDOW] rather than a `production-*` twin.
         */
        val PRODUCTION_TRICKWINDOW = PRODUCTION.copy(
            id = "production-trickwindow",
            combatTricksWaitForBlocks = true,
        )

        /**
         * The promotion candidate: [PRODUCTION_CANDIDATE_LANDSEQ] plus both halves of the combat
         * trick window — hold the trick until blocks are in, and give the pre-damage window enough
         * budget to spend it.
         *
         * The two flags are one change and must be measured as one. Measured on the same board (an
         * unblocked 2/2, Giant Growth, opponent at 5) `production-candidate-landseq` **passes** —
         * the window is graded `ROUTINE`, and at 200 ms that drops the simulation-refined target
         * pick that would have found the kill. Fixing that alone makes the same agent cast the
         * trick in `DECLARE_ATTACKERS` instead, which is the telegraph [combatTricksWaitForBlocks]
         * exists to stop. Either flag on its own trades one mistake for the other.
         *
         * On the 83-puzzle suite it takes the live pair from **73/83 to 76/83**, and the three it
         * closes are every combat-trick conversion the agent was missing — `instants-02` (pump the
         * blocked attacker), `instants-03` (pump the blocker) and the new `instants-07` (pump for
         * exact lethal). Its failing set is a strict subset of `production-candidate-landseq`'s, so
         * nothing was traded for them. Both come from the budget half: two of the three predate
         * this work and were never diagnosed, because the missing search looks exactly like a
         * missing evaluation until you vary the tier.
         *
         * What a player faced in a real game until [PRODUCTION_CANDIDATE_RACECLOCK] replaced it in
         * [EngineAiPlayerController]. Kept unchanged as the baseline that promotion was measured
         * against. (No end date here on purpose — the dates on the four entries above it already run
         * ahead of the commit clock, and adding a fifth would make the sequence contradict itself.)
         *
         * Promoted on the usual bar, **arena-neutral and a puzzle ahead**, but read the sample size
         * before quoting it. `just arena production-candidate-landseq production-candidate-trickwindow
         * 100` measured the baseline at **47.0%, CI [43.0%, 50.0%]**, 47W-53L, 100/100 completed —
         * so the interval spans parity (at its upper edge) and the point estimate favours this
         * agent. That is a pass, and it is **100 games, not the 300** the three promotions above it
         * were held to: enough to rule out a large regression, not enough to resolve a small one.
         * The puzzle side is where the evidence is, at +3 with nothing traded.
         *
         * If a later run comes back below parity, revert the two call sites
         * ([EngineAiPlayerController] and [AiProfileSelector]'s fallback) rather than the flags:
         * both are off for every other profile, so backing the promotion out costs nothing and
         * loses no measurement.
         */
        val PRODUCTION_CANDIDATE_TRICKWINDOW = PRODUCTION_CANDIDATE_LANDSEQ.copy(
            id = "production-candidate-trickwindow",
            combatTricksWaitForBlocks = true,
            // A fresh policy rather than a derived one, because `budgetPolicy` is typed as the
            // interface and there is nothing to copy from. Sound only while the inherited policy is
            // `TieredBudgetPolicy()` at its default size — which it is, on [PRODUCTION_CANDIDATE];
            // if that ever takes a `normalMillis`, this line has to carry it too or the promotion
            // run silently measures two changes.
            budgetPolicy = TieredBudgetPolicy(preDamageCombatIsNormal = true),
        )

        /**
         * [discountedRaceClock] alone on top of [PRODUCTION], so a puzzle or an arena point that
         * moves is attributable to it — the same isolation [PRODUCTION_LANDSEQ] gives land
         * sequencing.
         *
         * **The arena says this is a real strength gain, and the puzzle suite says it costs
         * nothing.** `just arena production production-raceclock 300` measured `production` at
         * **43.7%, CI [40.0%, 47.7%]**, 131W-169L, 300/300 completed, 0 illegal actions — the whole
         * interval below parity, which is the first time one of these evaluator fixes has moved the
         * arena at all rather than merely failing to break it. On the 83-puzzle suite it is level at
         * 71/83, closing `lastchance-05`, `race-03` and `timing-01` and losing `activate-04`,
         * `instants-03` and `removal-03`.
         *
         * That trade is the second finding, and it is about `BoardPresence` rather than about this
         * term. All three losses are puzzles that pass today *because* the sentinel is out of scale,
         * standing in for board-quality the evaluator gets wrong:
         *  - `activate-04` sends the ping at the opponent's face rather than at a 3/3 only because a
         *    1-power board makes one point of face damage worth a whole turn of clock. Behind it,
         *    `BoardPresence.creatureValue` discounts a *damaged* creature by up to half — though
         *    marked damage wears off at cleanup, which is the exact case the
         *    `temporaryPTModification` discount five lines above it was written to avoid.
         *  - `removal-03` kills the Hill Giant rather than the Pacifism'd Craw Wurm only because the
         *    pacified creature contributes no `attackPotential`, so killing the other one sends the
         *    opponent to the 99-turn sentinel. Behind it, a creature that cannot attack at all is
         *    discounted by ×0.85.
         *
         * Fix those two and the trade should become a straight gain. Neither belongs in this change:
         * each is its own flag, its own attribution column and its own arena run.
         */
        val PRODUCTION_RACECLOCK = PRODUCTION.copy(
            id = "production-raceclock",
            discountedRaceClock = true,
        )

        /**
         * [PRODUCTION_CANDIDATE_TRICKWINDOW] plus [discountedRaceClock] — the agent that stops
         * pricing an empty board as a 99-turn clock.
         *
         * What a player faced in a real game until [PRODUCTION_CANDIDATE_PATIENCE] replaced it in
         * [EngineAiPlayerController]. Kept unchanged as the baseline that promotion is measured
         * against.
         *
         * The first promotion here to clear the bar on the *arena* half rather than on the puzzle
         * half. `just arena production-candidate-trickwindow production-candidate-raceclock 300`
         * measured the baseline at **45.3%, CI [41.3%, 49.3%]**, 136W-164L, 300/300 completed, 0
         * illegal actions — the whole interval below parity, with rollouts on both seats. The term
         * isolated on `production` (`just arena production production-raceclock 300`) says the same
         * thing more strongly: **43.7%, CI [40.0%, 47.7%]**, 131W-169L. Two independent 300-game
         * runs, neither CI touching parity.
         *
         * On the suite it is level at 76/83, closing `lastchance-05` and `race-03` and losing
         * `activate-04` and `removal-03` — the two `BoardPresence` weaknesses [PRODUCTION_RACECLOCK]
         * itemizes, which the old term's sentinel had been masking. Level is normally *below* the
         * bar; it is a pass here because the arena, which is the scoreboard that matters and the one
         * these fixes usually cannot move, is unambiguous in both columns.
         *
         * If a later run comes back below parity, revert the two call sites
         * ([EngineAiPlayerController] and [AiProfileSelector]'s fallback) rather than the flag: it
         * is off for every other profile, so backing the promotion out costs nothing and loses no
         * measurement.
         */
        val PRODUCTION_CANDIDATE_RACECLOCK = PRODUCTION_CANDIDATE_TRICKWINDOW.copy(
            id = "production-candidate-raceclock",
            discountedRaceClock = true,
        )

        /**
         * [holdRemovalForBetterTargets] alone on top of [PRODUCTION], so a puzzle or an arena point
         * that moves is attributable to it — the same isolation [PRODUCTION_LANDSEQ] gives land
         * sequencing.
         *
         * Read this column for what patience *costs*, not for what it closes. `timing-01`, the
         * puzzle the term exists for, cannot move here: `PRODUCTION` scores the race in turns, and
         * the `99.0` no-attacker sentinel prices killing the opponent's only creature at about +160
         * — see [PRODUCTION_RACECLOCK] for the arithmetic. What this column *can* say is whether
         * holding removal breaks any of the 86 positions that have nothing to do with it, and the
         * answer is no: **73/86, failing set identical to `production`'s.** A term that moves
         * nothing on the agent it cannot help is the cheapest evidence available that it is not
         * quietly taxing every removal spell in the suite.
         */
        val PRODUCTION_PATIENCE = PRODUCTION.copy(
            id = "production-patience",
            holdRemovalForBetterTargets = true,
        )

        /**
         * The promotion candidate: [PRODUCTION_CANDIDATE_RACECLOCK] plus [holdRemovalForBetterTargets]
         * — the agent that stops spending its removal on the first small creature it sees.
         *
         * On the 86-puzzle suite it takes the live pair from **78/86 to 80/86**, closing both
         * puzzles the term names — `removal-07` (Murder on a 1/1 with slack in hand) and
         * `timing-01`, which `PuzzleSuiteTest.KNOWN_FAILURES` has recorded since Phase 2c as "the
         * exact case `HoldPolicy` declines on purpose". Its failing set is a **strict subset** of
         * `production-candidate-raceclock`'s, so nothing was traded for them; `removal-08` and
         * `removal-09` — the same board with a full hand and on turn twenty — stay passing, which
         * is what says the AI is weighing a trade rather than refusing to spend removal.
         *
         * What a player faced in a real game until [PRODUCTION_CANDIDATE_BOARDVALUE] replaced it in
         * [EngineAiPlayerController]. Kept unchanged as the baseline that promotion was measured
         * against.
         *
         * **Promoted on the puzzle half; the arena half came back null rather than neutral.**
         * `just arena production-candidate-raceclock production-candidate-patience 100` measured
         * **50.0%, CI [50.0%, 50.0%]**, 50W-50L, 100/100 completed, 0 illegal actions — and all 50
         * pairs at 1-1-0, where the three runs before this one had 10, 36 and 37 decisive pairs out
         * of 150. A zero-width CI is a fact about the measurement before it is one about the agent:
         * this says the flag changes the outcome of a real sealed game *rarely*, not that it is
         * worthless and not that it is safe.
         *
         * The isolation column says the same thing (`production` vs `production-patience`, 100
         * games, 30 s: 50.0%, 0 decisive pairs), so it was measured directly rather than argued
         * about: instrumenting `discount()` over 20 games puts the fire rate at **about once per
         * game** — 19 non-zero discounts in 463 turns. Real, and far smaller than 50 pairs can
         * resolve. Notably the three releases are *not* what makes it rare (13 stops against 27
         * that reached the bar), so lengthening the patience window is not the lever if this is
         * ever tuned for more effect. Full numbers, the pair-distribution table and a harness
         * caveat that cost two discarded measurements: `docs/ai/baseline-metrics.md`.
         *
         * If a later run comes back below parity, revert the two call sites
         * ([EngineAiPlayerController] and [AiProfileSelector]'s fallback) rather than the flag: it
         * is off for every other profile, so backing the promotion out costs nothing and loses no
         * measurement.
         */
        val PRODUCTION_CANDIDATE_PATIENCE = PRODUCTION_CANDIDATE_RACECLOCK.copy(
            id = "production-candidate-patience",
            holdRemovalForBetterTargets = true,
        )

        /**
         * [CreatureValuation.markedDamageFadesAtCleanup] alone on top of [PRODUCTION], so a puzzle
         * or an arena point that moves is attributable to it — the same isolation
         * [PRODUCTION_LANDSEQ] gives land sequencing.
         */
        val PRODUCTION_DAMAGEFADES = PRODUCTION.copy(
            id = "production-damagefades",
            creatureValuation = CreatureValuation(markedDamageFadesAtCleanup = true),
        )

        /**
         * [CreatureValuation.cantAttackCostsPower] alone on top of [PRODUCTION], same isolation.
         *
         * Expected to be quiet on the puzzle it exists for. `removal-03` passes on [PRODUCTION] for
         * the wrong reason — the turns-form race sentinel, not the pacified Wurm's board value — so
         * this column says what the term *costs* across the other 86 positions, and
         * [PRODUCTION_CANDIDATE_BOARDVALUE] is where it can actually close anything. Same shape as
         * [PRODUCTION_PATIENCE]'s column.
         */
        val PRODUCTION_PACIFIED = PRODUCTION.copy(
            id = "production-pacified",
            creatureValuation = CreatureValuation(cantAttackCostsPower = true),
        )

        /**
         * The promotion candidate: [PRODUCTION_CANDIDATE_PATIENCE] plus both halves of
         * [CreatureValuation] — the agent that stops calling one point of damage progress and stops
         * paying full price for a creature that cannot attack.
         *
         * Two flags in one candidate because they are one finding. [PRODUCTION_RACECLOCK]'s KDoc
         * itemized both, in the same paragraph, as the reason its arena win came with a trade:
         * `activate-04` and `removal-03` both regressed when the `99.0` no-attacker sentinel stopped
         * masking them, and "fix those two and the trade should become a straight gain" is the
         * prediction this profile tests. They stay separate fields so either can be reverted alone,
         * and each has its own attribution column above.
         *
         * What a player faced in a real game until [PRODUCTION_CANDIDATE_CANTRIP] replaced it in
         * [EngineAiPlayerController]. Kept unchanged as the baseline that promotion was measured
         * against.
         *
         * **The prediction held, on both halves.** On the 87-puzzle suite it takes the live pair
         * from **81/87 to 83/87**, closing exactly the two the race clock had traded, with a failing
         * set that is a **strict subset** of `production-candidate-patience`'s. And the arena, for
         * the second time in this sequence and by the largest margin yet:
         * `just arena production-candidate-patience production-candidate-boardvalue 300` measured
         * the baseline at **45.3%, CI [42.0%, 48.7%]**, 136W-164L, 300/300 completed, 0 illegal
         * actions — the whole interval below parity. This did not merely clear the "arena-neutral
         * and a puzzle ahead" bar, it cleared the arena half outright.
         *
         * The attribution columns are the other half of the evidence, and they are deliberately
         * *empty*: [PRODUCTION_DAMAGEFADES] and [PRODUCTION_PACIFIED] each leave `production`'s
         * failing set **identical**, at 74/87. Neither term can close its own puzzle on a baseline
         * that still scores the race in turns, and neither costs anything across the other 86
         * positions — which is the cheapest available evidence that what moved here is the
         * interaction the KDoc predicted rather than two independent nudges.
         *
         * If a later run comes back below parity, revert the two call sites
         * ([EngineAiPlayerController] and [AiProfileSelector]'s fallback) rather than the flags:
         * both are off for every other profile, so backing the promotion out costs nothing and
         * loses no measurement.
         */
        val PRODUCTION_CANDIDATE_BOARDVALUE = PRODUCTION_CANDIDATE_PATIENCE.copy(
            id = "production-candidate-boardvalue",
            creatureValuation = CreatureValuation(
                markedDamageFadesAtCleanup = true,
                cantAttackCostsPower = true,
            ),
        )

        /**
         * [cashCantripsInTheEndStep] alone on top of [PRODUCTION], so a puzzle or an arena point
         * that moves is attributable to it — the same isolation [PRODUCTION_LANDSEQ] gives land
         * sequencing.
         *
         * Unlike [PRODUCTION_PATIENCE]'s and [PRODUCTION_PACIFIED]'s columns, this one *can* close
         * its puzzle here: `timing-05` needs nothing from the race clock, so it moves wherever
         * [useCardIntent] is on. Read it for `instants-06` as much as for `timing-05` — the pair is
         * the point, and a column that closes both has broken the negative control rather than
         * fixed anything.
         *
         * **Measured, and it does exactly that: 74/87 → 75/87, closing `timing-05` and nothing
         * else, with `instants-06` held.** Which makes this column the interesting one in the pair,
         * because [PRODUCTION_CANDIDATE_CANTRIP] — the same flag on the live agent — does *not*
         * close it. See there.
         */
        val PRODUCTION_CANTRIP = PRODUCTION.copy(
            id = "production-cantrip",
            cashCantripsInTheEndStep = true,
        )

        /**
         * The cantrip window on top of what is live — **84/87**, closing `timing-05`, with a
         * failing set that is a strict subset of [PRODUCTION_CANDIDATE_BOARDVALUE]'s.
         *
         * It first measured *level* with its baseline, failing the one puzzle it exists for on the
         * exact flag that closes it one column over, and the reason is worth more than the puzzle
         * was: it was the **harness**, not the agent. `PuzzleRunner` stocked every puzzle library
         * with basic lands, so the card an Opt draws was a Forest — and [landDropIsNotCardLoss],
         * live since 2026-08-08, stops counting one land held against an unused land drop. That is a
         * simplification rather than a truth about lands, and a costly one here: drawing a Forest
         * therefore read as drawing *nothing* and stepped off the
         * topdeck cliff, which priced casting the cantrip at −4.45 against passing where the same
         * agent without that one flag said −0.45. A 1.5-point window cannot cover four points of
         * measurement error, and the term looked broken.
         *
         * The `production` column was what made it findable: [PRODUCTION_CANTRIP] closes
         * `timing-05` cleanly, because a greedy agent with no land-drop accounting never sees the
         * artifact. **A term that works on the isolation column and not on the live agent is the
         * signal to go and look at the leaf**, not to argue about rollout scale or budget tiers —
         * both of which were the wrong first guesses here. `PuzzleRunner.stockLibraries` carries the
         * fix and the general rule.
         *
         * What a player faced in a real game until [PRODUCTION_CANDIDATE_COUNTERPATIENCE] replaced it
         * in [EngineAiPlayerController]. Kept unchanged as the baseline that promotion was measured
         * against.
         *
         * Promoted on the puzzle half, with the arena half returning the same **degenerate null**
         * the patience promotion did: `just arena production-candidate-boardvalue
         * production-candidate-cantrip 100` measured **50.0%, CI [50.0%, 50.0%]**, 50W-50L,
         * 100/100 completed, 0 illegal actions — and all 50 pairs at 1-1-0. Read that as "this term
         * changes the outcome of a real sealed game rarely", which is what the mechanism predicts:
         * it fires on turns where the AI holds an instant-speed cantrip and nothing better at
         * exactly the opponent's end step. A CI spanning parity is a pass by the standing bar, and
         * the evidence here is the puzzle side, at +1 with nothing traded.
         *
         * If a later run comes back below parity, revert the two call sites
         * ([EngineAiPlayerController] and [AiProfileSelector]'s fallback) rather than the flag.
         */
        val PRODUCTION_CANDIDATE_CANTRIP = PRODUCTION_CANDIDATE_BOARDVALUE.copy(
            id = "production-candidate-cantrip",
            cashCantripsInTheEndStep = true,
        )

        /**
         * [priceLandsInHandAsMana] alone on top of [PRODUCTION], so a puzzle or an arena point that
         * moves is attributable to it — the same isolation [PRODUCTION_LANDSEQ] gives land
         * sequencing.
         *
         * This is the column to read for what the *model* does, uncontaminated by
         * [landDropIsNotCardLoss], which it supersedes and which `PRODUCTION` does not carry.
         * `sequencing-02` is the verdict that should move: it is the puzzle the earmark was built
         * for, and if pricing a land honestly does not also close it, the model is wrong on the one
         * case it has to get right.
         */
        val PRODUCTION_MANALANDS = PRODUCTION.copy(
            id = "production-manalands",
            priceLandsInHandAsMana = true,
        )

        /**
         * [PRODUCTION_CANDIDATE_CANTRIP] plus [priceLandsInHandAsMana] — the agent that stops
         * pricing the land in its hand at nothing.
         *
         * Unlike the four promotions before it, this one is **expected to move the arena in one
         * direction or the other rather than sit at parity**, and should be read that way. Every
         * other term in this sequence fires on a specific shape — a pacified creature, a cantrip at
         * an end step, removal aimed at a 1/1 — and the two that returned degenerate null CIs did so
         * because those shapes are rare. This one changes what *every hand containing a land* is
         * worth, on every evaluation, including inside every rollout. A null result here would
         * itself be surprising and would mean something is not wired.
         *
         * [landDropIsNotCardLoss] stays set on this profile and is simply not read, so the diff
         * against its baseline is one flag and reverting is one line.
         */
        val PRODUCTION_CANDIDATE_MANALANDS = PRODUCTION_CANDIDATE_CANTRIP.copy(
            id = "production-candidate-manalands",
            priceLandsInHandAsMana = true,
        )

        /**
         * [holdCountersForBetterSpells] alone on top of [PRODUCTION], so a puzzle or an arena point
         * that moves is attributable to it — the same isolation [PRODUCTION_LANDSEQ] gives land
         * sequencing.
         *
         * This column **cannot** close its own puzzle, and that is not a failure of the term:
         * `production` already passes `respond-02`, because a greedy agent declines to counter there
         * for reasons of its own. So what it measures is what the term *costs* across the other 86
         * positions — the same reading [PRODUCTION_PATIENCE]'s and [PRODUCTION_PACIFIED]'s columns
         * get, and for the same structural reason.
         *
         * **Measured: 74/87, a failing set identical to [PRODUCTION]'s.** Nothing moves in either
         * direction, which is the cheapest available evidence that what closes `respond-02` one
         * column over is this term rather than an interaction, and that no counter the AI *should*
         * make was traded for it.
         */
        val PRODUCTION_COUNTERPATIENCE = PRODUCTION.copy(
            id = "production-counterpatience",
            holdCountersForBetterSpells = true,
        )

        /**
         * The promotion candidate: [PRODUCTION_CANDIDATE_CANTRIP] plus [holdCountersForBetterSpells]
         * — the agent that stops spending its only counterspell on the first two-drop it sees.
         *
         * Stacked on [PRODUCTION_CANDIDATE_CANTRIP] rather than [PRODUCTION_CANDIDATE_MANALANDS]
         * because the cantrip window is what [EngineAiPlayerController] actually points at; the
         * manalands model is a live experiment whose arena half is still out, and a candidate has to
         * be one flag away from what players face. If manalands promotes first, re-base this on it
         * and re-measure rather than assuming the two are independent.
         *
         * **Measured: 84/87 → 85/87**, closing `respond-02`, with a failing set that is a strict
         * subset of [PRODUCTION_CANDIDATE_CANTRIP]'s — what is left is `respond-05` and `timing-03`,
         * both of which need a horizon past the current resolution rather than a term.
         *
         * The negative controls are the rest of its own category — `respond-01` (Serra Angel), `-03`
         * (Wrath), `-04` (Murder aimed at our Angel) and `-06` (Negate over Essence Scatter) — all
         * four cast by a *tapped out* opponent, so
         * [com.wingedsheep.ai.engine.knowledge.CounterPatience]'s bar is zero there by construction.
         * All four hold, as do the other 82 positions.
         *
         * **What a player faces in a real game today** — see [EngineAiPlayerController].
         *
         * Promoted on the puzzle half, with the arena half returning the same **degenerate null**
         * the patience and cantrip promotions did: `just arena production-candidate-cantrip
         * production-candidate-counterpatience 100` measured **50.0%, CI [50.0%, 50.0%]**,
         * 49W-49L-2D, 0 illegal actions — and every scored pair at 1-1-0. Read that as "this term
         * changes the outcome of a real sealed game rarely", which is what the mechanism predicts:
         * it fires only on a turn where the AI holds a counterspell against a spell whose caster
         * still has mana up. A CI spanning parity is a pass by the standing bar, and the evidence
         * here is the puzzle side, at +1 with nothing traded.
         *
         * The two unfinished games were a pre-existing `NoClassDefFoundError` on a test worker's
         * classpath (`sdk.scripting.RetainUnspentColoredMana`, a class that exists in source and in
         * `mtg-sdk/build`), not an agent fault, and they hit both sides of the same pair.
         *
         * If a later run comes back below parity, revert the two call sites
         * ([EngineAiPlayerController] and [AiProfileSelector]'s fallback) rather than the flag: it
         * is off for every other profile, so backing the promotion out costs nothing and loses no
         * measurement.
         */
        val PRODUCTION_CANDIDATE_COUNTERPATIENCE = PRODUCTION_CANDIDATE_CANTRIP.copy(
            id = "production-candidate-counterpatience",
            holdCountersForBetterSpells = true,
        )

        /**
         * [holdFlashPermanentsForAmbush] alone on top of [PRODUCTION], so a puzzle or an arena point
         * that moves is attributable to it — the same isolation [PRODUCTION_COUNTERPATIENCE] gives
         * counter patience.
         *
         * Unlike that column this one *can* close its own puzzle, because the mistake is not one a
         * greedy agent declines to make for reasons of its own: `production` already has
         * [useCardIntent], so it reads Restoration Angel's flash, types it `Speed.INSTANT`, finds no
         * branch that claims it, and jams it in the main phase exactly as the live agent does.
         *
         * **Measured: 78/92 → 79/92**, closing `instants-09` and nothing else, with every other
         * category byte-identical to [PRODUCTION]'s. A term that fires on one narrow shape and
         * costs nothing across the other 91 positions is what the isolation column is for.
         */
        val PRODUCTION_AMBUSH = PRODUCTION.copy(
            id = "production-ambush",
            holdFlashPermanentsForAmbush = true,
        )

        /**
         * The promotion candidate: [PRODUCTION_CANDIDATE_COUNTERPATIENCE] plus
         * [holdFlashPermanentsForAmbush] — the agent that stops dumping its flash creatures into its
         * own main phase.
         *
         * Stacked on [PRODUCTION_CANDIDATE_COUNTERPATIENCE] because that is what
         * [com.wingedsheep.server.game.EngineAiPlayerController] actually points at, and a candidate
         * has to be one flag away from what players face — the same rule
         * [PRODUCTION_CANDIDATE_COUNTERPATIENCE]'s own KDoc states about not stacking on the
         * manalands experiment.
         *
         * **Measured: 89/92 → 90/92**, closing `instants-09` with a failing set that is a strict
         * subset of [PRODUCTION_CANDIDATE_COUNTERPATIENCE]'s — what is left is `respond-05` and
         * `timing-03`, the same two that need a horizon rather than a term. The `instants` category
         * goes 12/13 → **13/13** and every other category is unchanged.
         *
         * Its controls are the four positions added alongside it, all of which pass on
         * [PRODUCTION] already and still pass here: `instants-10` (the ambush itself, at their
         * declare-attackers), `-11` (flash *and* haste), `-12` (an ETB that taps a blocker before
         * we attack) and `-13` (past the patience horizon). `instants-10` is not a fix — it passes
         * everywhere — and it is in the suite for the reason `HoldingInstantsPuzzles`' own header
         * gives: a category of "don't cast" positions scores 100% for an agent that never casts
         * anything, so the half that says *do* has to be asserted too.
         *
         * The arena half returned the sequence's **fourth degenerate null**: `just arena
         * production-candidate-counterpatience production-candidate-ambush 100` measured **50.0%,
         * CI [50.0%, 50.0%]**, 100/100 completed, 0 illegal actions, every scored pair 1-1-0. Read
         * that as "this term changes the outcome of a real sealed game rarely", which is what the
         * mechanism predicts — it fires only on a turn where the AI holds a flash permanent with
         * the ambush window still ahead. A CI spanning parity is a pass by the standing bar, and
         * the evidence is the puzzle side, at +1 with nothing traded.
         *
         * If a later arena run comes back below parity, revert the two call sites
         * (`EngineAiPlayerController` and [AiProfileSelector]'s fallback) rather than the flag: it is
         * off for every other profile, so backing the promotion out costs nothing and loses no
         * measurement.
         */
        val PRODUCTION_CANDIDATE_AMBUSH = PRODUCTION_CANDIDATE_COUNTERPATIENCE.copy(
            id = "production-candidate-ambush",
            holdFlashPermanentsForAmbush = true,
        )

        /**
         * [holdExpiringGrantsForCombat] alone on top of [PRODUCTION], so a puzzle or an arena point
         * that moves is attributable to it — the same isolation [PRODUCTION_AMBUSH] gives the
         * ambush window.
         *
         * Like that column this one can close its own puzzle unaided: `production` already has
         * [useCardIntent], so the catalog resolves Olivia's Dragoon's ability and the flag is the
         * only thing standing between the position and a floor.
         *
         * **Measured: 81/96 → 82/96**, closing `instants-14` and nothing else, with every other
         * category byte-identical to [PRODUCTION]'s. A term that fires on one narrow shape and
         * costs nothing across the other 95 positions is what the isolation column is for.
         */
        val PRODUCTION_EXPIRING = PRODUCTION.copy(
            id = "production-expiring",
            holdExpiringGrantsForCombat = true,
        )

        /**
         * The promotion candidate: [PRODUCTION_CANDIDATE_COUNTERPATIENCE] plus
         * [holdExpiringGrantsForCombat] — the agent that stops pitching cards for keywords it has
         * nothing to spend them on.
         *
         * Stacked on [PRODUCTION_CANDIDATE_COUNTERPATIENCE], **not** on
         * [PRODUCTION_CANDIDATE_AMBUSH], because that is what
         * [com.wingedsheep.ai.engine.EngineAiPlayerController] actually points at: the ambush
         * flag's own promotion never reached the call site, so stacking on it would make this
         * candidate two flags from what players face and its arena number unattributable.
         *
         * Its controls are the two positions added alongside it: `instants-15` (the same ability at
         * the opponent's declare-attackers, where the window is released and the block it buys is
         * real) and `instants-16` (the same board at a full hand, where the discard is the card
         * cleanup was taking anyway). A term that only ever says "don't" scores well on a suite by
         * never playing, which is why the half that says *do* is asserted too.
         *
         * **Measured: 91/96 → 92/96**, closing `instants-14` with a failing set that is a strict
         * subset of [PRODUCTION_CANDIDATE_COUNTERPATIENCE]'s. The `instants` category goes 14/17 →
         * 15/17 and every other category is byte-identical; what is left is `instants-08`,
         * `respond-05`, `timing-01` and `timing-03`, none of which this term is about.
         *
         * The arena half returned another **degenerate null**: `just arena
         * production-candidate-counterpatience production-candidate-expiring 100` measured **50.0%,
         * CI [50.0%, 50.0%]**, 100/100 completed, 0 illegal actions, and *every* scored pair 1-1-0.
         * Pairs that identical mean the term did not fire at all across 100 BLB sealed games, which
         * the mechanism predicts — it needs a permanent with an instant-speed ability whose only
         * payoff expires, held in a pre-combat window, and BLB is not a set full of those. Read the
         * arena as **no regression**, not as evidence of gain; the evidence for the gain is the
         * puzzle side and the game it was taken from, which was neither BLB nor sealed.
         *
         * If a later arena run comes back below parity, revert the one call site
         * ([com.wingedsheep.ai.engine.EngineAiPlayerController]) rather than the flag: it is off for
         * every other profile, so backing the promotion out costs nothing and loses no measurement.
         */
        val PRODUCTION_CANDIDATE_EXPIRING = PRODUCTION_CANDIDATE_COUNTERPATIENCE.copy(
            id = "production-candidate-expiring",
            holdExpiringGrantsForCombat = true,
        )

        /**
         * [holdFlashPermanentsForAmbush] on top of [PRODUCTION_CANDIDATE_EXPIRING] — the last pinned
         * candidate [LIVE] builds on — so `just arena production-candidate-expiring
         * production-candidate-expiring-ambush` measures this flag and nothing else. [LIVE] ships it.
         *
         * [PRODUCTION_CANDIDATE_AMBUSH] passed its gate (100 games at parity, 0 illegal actions,
         * `instants-09` closed) but its promotion never reached the controller, and every later
         * candidate was stacked on the one without it. An AI-vs-AI log then showed what the gap
         * cost: Little Bear flashed in during the AI's own upkeep, in response to its own delayed
         * Bird-token trigger, with its ETB fizzling for want of a target. The same promotion also
         * narrowed [com.wingedsheep.ai.engine.knowledge.AmbushWindow]'s stack release to objects the
         * opponent controls, which is why it was releasing there.
         */
        val PRODUCTION_CANDIDATE_EXPIRING_AMBUSH = PRODUCTION_CANDIDATE_EXPIRING.copy(
            id = "production-candidate-expiring-ambush",
            holdFlashPermanentsForAmbush = true,
        )

        /** [permanentCastIsNotCardLoss] alone on top of [PRODUCTION], for attribution. */
        val PRODUCTION_DEPLOY = PRODUCTION.copy(
            id = "production-deploy",
            permanentCastIsNotCardLoss = true,
        )

        /**
         * [PRODUCTION_CANDIDATE_EXPIRING] plus [permanentCastIsNotCardLoss] — the agent that stops
         * hoarding castable permanents. Stacked on the profile the 2026-10-09 game logs were taken
         * with, so the cited misplays are measured against the agent that made them.
         */
        val PRODUCTION_CANDIDATE_DEPLOY = PRODUCTION_CANDIDATE_EXPIRING.copy(
            id = "production-candidate-deploy",
            permanentCastIsNotCardLoss = true,
        )

        /**
         * [castabilityAwareCardSelection] alone on top of [PRODUCTION], so a puzzle or an arena
         * point that moves is attributable to it.
         */
        val PRODUCTION_CARDSELECT = PRODUCTION.copy(
            id = "production-cardselect",
            castabilityAwareCardSelection = true,
        )

        /**
         * [PRODUCTION_CANDIDATE_EXPIRING] — the candidate [LIVE] starts from — plus
         * [castabilityAwareCardSelection]. The promotion gate is `just arena
         * production-candidate-expiring production-candidate-cardselect 300`.
         */
        val PRODUCTION_CANDIDATE_CARDSELECT = PRODUCTION_CANDIDATE_EXPIRING.copy(
            id = "production-candidate-cardselect",
            castabilityAwareCardSelection = true,
        )

        /**
         * [refuseUnspendableGrants] alone on top of [PRODUCTION], so a puzzle or an arena point
         * that moves is attributable to it and nothing else.
         *
         * Without [holdExpiringGrantsForCombat] this column carries only the "nothing can spend
         * it" floors — a grant no fight left this turn can use, one already in force, a trick on a
         * creature out of combat. The deferral floor, and the long-game release this flag removes
         * from it, belong to [PRODUCTION_CANDIDATE_NOOP].
         */
        val PRODUCTION_NOOP = PRODUCTION.copy(
            id = "production-noop",
            refuseUnspendableGrants = true,
        )

        /**
         * The promotion candidate: [PRODUCTION_CANDIDATE_EXPIRING] plus [refuseUnspendableGrants]
         * — the agent that stops buying end-of-turn payoffs it has nothing to spend on. Stacked on
         * the profile the 24-game log review was taken from, so the positions it cites are the
         * ones this changes.
         */
        val PRODUCTION_CANDIDATE_NOOP = PRODUCTION_CANDIDATE_EXPIRING.copy(
            id = "production-candidate-noop",
            refuseUnspendableGrants = true,
        )

        /**
         * [chumpOnlyWhenInDanger] alone on top of [PRODUCTION], so a puzzle or an arena point that
         * moves is attributable to it.
         */
        val PRODUCTION_CHUMPGATE = PRODUCTION.copy(
            id = "production-chumpgate",
            chumpOnlyWhenInDanger = true,
        )

        /**
         * [chumpOnlyWhenInDanger] on top of [PRODUCTION_CANDIDATE_EXPIRING] — the last pinned
         * candidate [LIVE] builds on, so the arena gate `just arena production-candidate-expiring
         * production-candidate-chumpgate` measures this flag and nothing else. [LIVE] ships it.
         */
        val PRODUCTION_CANDIDATE_CHUMPGATE = PRODUCTION_CANDIDATE_EXPIRING.copy(
            id = "production-candidate-chumpgate",
            chumpOnlyWhenInDanger = true,
        )

        /**
         * The attack-decision fixes from the 2026-10-09 AI game-log review, on top of [PRODUCTION],
         * so a puzzle or an arena point can be attributed to them alone.
         *
         * Two flags, one per half of the attack decision that review found broken:
         * - [priceCrackBackAsLife] — the hold-back half. The flat −3.0 only fires at exactly lethal,
         *   and the evaluator prices the attack's own damage on a curve that is steepest at low
         *   life, so near the end of a race it routinely outbid the crack-back: at 8 life against
         *   15 power, swinging two creatures at an opponent on 7 bought 8.0 of life value against a
         *   3.0 penalty, and the AI died to the swing back (game 17 turn 21). Charged as life the
         *   same crack-back costs `lifeValue(8) − lifeValue(dead)` = 118. Also game 13 turn 17
         *   (sent its only blocker at 9 life, took 6) and game 23 turns 15–17 (a deathtouch 1/1
         *   attacking for one into a 7/7 it was the only answer to). Existing flag, never measured
         *   in the arena: its puzzle target was `race-03`, which it does not close.
         *   [crackBackWithoutChumps] rides with it: priced as life, a crack-back that lets every
         *   creature at home chump for free made holding a 2/2 back look better than attacking past
         *   a tapped 3/3 (`race-06`).
         * - [evasionAfterAttacking] — the free-attack half; see its KDoc.
         */
        val PRODUCTION_ATTACKS = PRODUCTION.copy(
            id = "production-attacks",
            priceCrackBackAsLife = true,
            crackBackWithoutChumps = true,
            evasionAfterAttacking = true,
        )

        /**
         * The attribution candidate: [PRODUCTION_CANDIDATE_EXPIRING], the last pinned baseline, plus
         * the attack flags of [PRODUCTION_ATTACKS]. All three also ship in [LIVE].
         */
        val PRODUCTION_CANDIDATE_ATTACKS = PRODUCTION_CANDIDATE_EXPIRING.copy(
            id = "production-candidate-attacks",
            priceCrackBackAsLife = true,
            crackBackWithoutChumps = true,
            evasionAfterAttacking = true,
        )

        /**
         * **What real players face.** [EngineAiPlayerController] builds this and nothing else.
         *
         * A named, stable home for the live configuration so a fix can ship by turning its flag on
         * *here*, in the same PR that adds it, instead of every promotion re-pointing the
         * controller at a fresh `production-candidate-*` id (which serialises parallel work behind
         * one line). The superseded candidates stay put as the baselines they were measured
         * against; `just arena production-candidate-expiring live 300` prices everything stacked
         * on top of the last pinned candidate.
         *
         * Add one line per shipped flag, with the arena interval that justified it in the KDoc of
         * the flag itself.
         */
        val LIVE = PRODUCTION_CANDIDATE_EXPIRING.copy(
            id = "live",
            castabilityAwareCardSelection = true,
            informedChoiceDecisions = true,
            refuseUnspendableGrants = true,
            targetPolarityFromEffect = true,
            chumpOnlyWhenInDanger = true,
            chumpForTheClock = true,
            permanentCastIsNotCardLoss = true,
            priceCrackBackAsLife = true,
            crackBackWithoutChumps = true,
            evasionAfterAttacking = true,
            pendingLandDropIsMana = true,
            selectionCountsByValue = true,
            holdUnusablePumps = true,
            fillUpToMaxTargets = true,
            refuseDeadSearches = true,
            pumpsNeedAPlannedAttack = true,
            fuelLoyaltyIsNotBoardValue = true,
            refuseEmptyPayoffs = true,
            drawWithIdleMana = true,
            surplusAwareLands = true,
            holdFlashPermanentsForAmbush = true,
            landDropUnlocksSpells = true,
            creatureValuation = PRODUCTION_CANDIDATE_EXPIRING.creatureValuation.copy(
                expiringStatsNeedAFight = true,
                statsReadTheBoard = true,
                growthPotential = true,
                entryTriggersAreSpent = true,
                thresholdsWholeBoard = true,
            ),
            activatedPumpsNeedAPlannedAttack = true,
            attackPlaneswalkers = true,
            defendPlaneswalkers = true,
            holdInstantSpeedDeploys = true,
            enablersFirst = true,
            fetchedLandDropFollowUp = true,
            recastBouncedPermanents = true,
            castGrantedGraveyardCards = true,
            precombatPumpsForThePlan = true,
            spendFuelWalkers = true,
            walkersPricedAsEngines = true,
            stackChumpsOnTramplers = true,
            freeGangBlocks = true,
            convokeLandsFirst = true,
            selectionSeesWhoseCards = true,
            topOrBottomWeighsTheDraw = true,
            attacksReadTheRace = true,
            taxCountersReadTheirMana = true,
            refuseWastedPayoffs = true,
            anticipateCombatResponses = true,
            anticipateTargetResponses = true,
            pressWhenAhead = true,
            lifelinkWaitsForBlocks = true,
            tapToGrowAtTheirEndStep = true,
            tapToPingAtTheirEndStep = true,
            vigilantTapRemovalAttacksFirst = true,
            minimalLethalInPods = true,
            blockTriggersKill = true,
            stressCrackBack = true,
            crackBackAfterCleanup = true,
            soundBlockMath = true,
            blockSearchTriesSwaps = true,
            departuresAreGone = true,
            holdRemovalForUnseenThreats = true,
            threatAwareDefender = true,
            borrowedCreaturesGoHome = true,
            castBansDenyTheirTurn = true,
            forcedAttacksOnTheirTurn = true,
            holdXSpellsForBiggerX = true,
            misaimedAurasAreNoAsset = true,
            curveAwareMulligan = true,
            surplusLandsReadTheHand = true,
            lookDigsForLand = true,
            libraryClock = true,
            oneShotManaIsMana = true,
            payoffsReadTheirFuel = true,
            finishersEndTheGame = true,
            marksBeforeTheSweep = true,
            suspendedCardsAreComing = true,
            exiledPermanentsComeBack = true,
            extraTurnsAreTurns = true,
            coinFlipsWeighBothSides = true,
            rollouts = PRODUCTION_CANDIDATE_EXPIRING.rollouts?.copy(staticPriorPlayouts = 1.0),
        )

        /**
         * [LIVE] without [com.wingedsheep.ai.engine.evaluation.CreatureValuation.growthPotential]:
         * `just arena live-without-growth live 300` measures the recurring +1/+1-counter growth
         * estimate on top of everything it ships with.
         */
        val LIVE_WITHOUT_GROWTH = LIVE.copy(
            id = "live-without-growth",
            creatureValuation = LIVE.creatureValuation.copy(growthPotential = false),
        )

        /**
         * [LIVE] without the combat-trade fixes found by `CombatTradePropertyTest` —
         * [crackBackAfterCleanup], [soundBlockMath], [blockSearchTriesSwaps] and
         * [com.wingedsheep.ai.engine.evaluation.CreatureValuation.thresholdsWholeBoard]:
         * `just arena live-without-trade-fixes live 300` prices them together.
         */
        val LIVE_WITHOUT_TRADE_FIXES = LIVE.copy(
            id = "live-without-trade-fixes",
            crackBackAfterCleanup = false,
            soundBlockMath = false,
            blockSearchTriesSwaps = false,
            creatureValuation = LIVE.creatureValuation.copy(thresholdsWholeBoard = false),
        )

        /**
         * [LIVE] without [pressWhenAhead]: `just arena live-without-pressure live 300` prices the
         * flag on top of everything it ships with.
         */
        val LIVE_WITHOUT_PRESSURE = LIVE.copy(
            id = "live-without-pressure",
            pressWhenAhead = false,
        )

        /**
         * [enablersFirst] alone on top of [PRODUCTION], so a puzzle or an arena point that moves is
         * attributable to it.
         */
        val PRODUCTION_ENABLERS = PRODUCTION.copy(
            id = "production-enablers",
            enablersFirst = true,
        )

        /**
         * [enablersFirst] on top of [PRODUCTION_CANDIDATE_EXPIRING] — the last pinned candidate
         * [LIVE] builds on — so `just arena production-candidate-expiring
         * production-candidate-enablers` measures this flag and nothing else. [LIVE] ships it.
         */
        val PRODUCTION_CANDIDATE_ENABLERS = PRODUCTION_CANDIDATE_EXPIRING.copy(
            id = "production-candidate-enablers",
            enablersFirst = true,
        )

        /**
         * [precombatPumpsForThePlan] alone on top of [PRODUCTION], so a puzzle or an arena point
         * that moves is attributable to it.
         */
        val PRODUCTION_PLANPUMPS = PRODUCTION.copy(
            id = "production-planpumps",
            precombatPumpsForThePlan = true,
        )

        /**
         * [precombatPumpsForThePlan] on top of [PRODUCTION_CANDIDATE_EXPIRINGSTATS] — the last pinned
         * candidate plus the end-of-turn-stats valuation whose blind spot it covers — so `just arena
         * production-candidate-expiringstats production-candidate-planpumps` measures this flag
         * and nothing else. [LIVE] ships it.
         */
        val PRODUCTION_CANDIDATE_PLANPUMPS = PRODUCTION_CANDIDATE_EXPIRING.copy(
            id = "production-candidate-planpumps",
            // [PRODUCTION_CANDIDATE_EXPIRINGSTATS]' two fields, spelled out: it is declared below.
            creatureValuation = PRODUCTION_CANDIDATE_EXPIRING.creatureValuation.copy(expiringStatsNeedAFight = true),
            activatedPumpsNeedAPlannedAttack = true,
            precombatPumpsForThePlan = true,
        )

        /**
         * [holdInstantSpeedDeploys] on top of [PRODUCTION_AMBUSH] — its first half refines that
         * profile's flag — so a puzzle or an arena point that moves is attributable to it.
         */
        val PRODUCTION_DEPLOYHOLD = PRODUCTION_AMBUSH.copy(
            id = "production-deployhold",
            holdInstantSpeedDeploys = true,
        )

        /**
         * [holdInstantSpeedDeploys] on top of [PRODUCTION_CANDIDATE_EXPIRING_AMBUSH] — the last
         * pinned candidate plus the flash hold it refines — so `just arena
         * production-candidate-expiring-ambush production-candidate-deployhold` measures this flag
         * and nothing else. [LIVE] ships it.
         */
        val PRODUCTION_CANDIDATE_DEPLOYHOLD = PRODUCTION_CANDIDATE_EXPIRING_AMBUSH.copy(
            id = "production-candidate-deployhold",
            holdInstantSpeedDeploys = true,
        )

        /**
         * [attackPlaneswalkers] alone on top of [PRODUCTION], so a puzzle or an arena point that
         * moves is attributable to it.
         */
        val PRODUCTION_WALKERATTACKS = PRODUCTION.copy(
            id = "production-walkerattacks",
            attackPlaneswalkers = true,
        )

        /**
         * [attackPlaneswalkers] on top of [PRODUCTION_CANDIDATE_EXPIRING] — the last pinned candidate
         * [LIVE] builds on — so `just arena production-candidate-expiring
         * production-candidate-walkerattacks` measures it and nothing else. [LIVE] ships it.
         */
        val PRODUCTION_CANDIDATE_WALKERATTACKS = PRODUCTION_CANDIDATE_EXPIRING.copy(
            id = "production-candidate-walkerattacks",
            attackPlaneswalkers = true,
        )

        /**
         * [defendPlaneswalkers] alone on top of [PRODUCTION], so a puzzle or an arena point that
         * moves is attributable to it.
         */
        val PRODUCTION_WALKERDEFENCE = PRODUCTION.copy(
            id = "production-walkerdefence",
            defendPlaneswalkers = true,
        )

        /**
         * [defendPlaneswalkers] on top of [PRODUCTION_CANDIDATE_EXPIRING] — the last pinned candidate
         * [LIVE] builds on — with [fuelLoyaltyIsNotBoardValue], whose refund it corrects, so `just
         * arena production-candidate-fuelloyalty production-candidate-walkerdefence` measures it and
         * nothing else. [LIVE] ships it.
         */
        val PRODUCTION_CANDIDATE_WALKERDEFENCE = PRODUCTION_CANDIDATE_EXPIRING.copy(
            id = "production-candidate-walkerdefence",
            fuelLoyaltyIsNotBoardValue = true,
            defendPlaneswalkers = true,
        )

        /**
         * [spendFuelWalkers] on top of [PRODUCTION_CANDIDATE_WALKERDEFENCE], whose walker pricing it
         * builds on, so `just arena production-candidate-walkerdefence
         * production-candidate-fuelwalkers` measures it and nothing else. [LIVE] ships it.
         */
        val PRODUCTION_CANDIDATE_FUELWALKERS = PRODUCTION_CANDIDATE_WALKERDEFENCE.copy(
            id = "production-candidate-fuelwalkers",
            spendFuelWalkers = true,
        )

        /**
         * [CreatureValuation.expiringStatsNeedAFight] and [activatedPumpsNeedAPlannedAttack] — the
         * two halves of "an end-of-turn pump is worth something only if a fight spends it" — on top
         * of [PRODUCTION], so a puzzle or an arena point that moves is attributable to them.
         */
        val PRODUCTION_EXPIRINGSTATS = PRODUCTION.copy(
            id = "production-expiringstats",
            creatureValuation = CreatureValuation(expiringStatsNeedAFight = true),
            activatedPumpsNeedAPlannedAttack = true,
        )

        /**
         * The same pair on top of [PRODUCTION_CANDIDATE_EXPIRING] — the last pinned candidate [LIVE]
         * builds on — so `just arena production-candidate-expiring production-candidate-expiringstats`
         * measures them and nothing else. [LIVE] ships both.
         */
        val PRODUCTION_CANDIDATE_EXPIRINGSTATS = PRODUCTION_CANDIDATE_EXPIRING.copy(
            id = "production-candidate-expiringstats",
            creatureValuation = PRODUCTION_CANDIDATE_EXPIRING.creatureValuation.copy(expiringStatsNeedAFight = true),
            activatedPumpsNeedAPlannedAttack = true,
        )

        /**
         * [surplusAwareLands] on top of [PRODUCTION_LANDDROP] — the flag needs
         * [landDropIsNotCardLoss], which [PRODUCTION] does not carry — so a puzzle or an arena point
         * that moves is attributable to it.
         */
        val PRODUCTION_SURPLUSLANDS = PRODUCTION_LANDDROP.copy(
            id = "production-surpluslands",
            surplusAwareLands = true,
        )

        /**
         * [surplusAwareLands] on top of [PRODUCTION_CANDIDATE_EXPIRING] — the last pinned candidate
         * [LIVE] builds on — so `just arena production-candidate-expiring
         * production-candidate-surpluslands` measures this flag and nothing else. [LIVE] ships it.
         */
        val PRODUCTION_CANDIDATE_SURPLUSLANDS = PRODUCTION_CANDIDATE_EXPIRING.copy(
            id = "production-candidate-surpluslands",
            surplusAwareLands = true,
        )

        /**
         * [oneShotManaIsMana] on top of [PRODUCTION_CANDIDATE_EXPIRING] — the last pinned candidate
         * [LIVE] builds on — so `just arena production-candidate-expiring
         * production-candidate-oneshotmana` measures this flag and nothing else. [LIVE] ships it.
         */
        val PRODUCTION_CANDIDATE_ONESHOTMANA = PRODUCTION_CANDIDATE_EXPIRING.copy(
            id = "production-candidate-oneshotmana",
            oneShotManaIsMana = true,
        )

        /**
         * [CreatureValuation.statsReadTheBoard] on top of [PRODUCTION_CANDIDATE_EXPIRING] — the last
         * pinned candidate [LIVE] builds on — so `just arena production-candidate-expiring
         * production-candidate-statsread` measures this flag and nothing else. [LIVE] ships it.
         */
        val PRODUCTION_CANDIDATE_STATSREAD = PRODUCTION_CANDIDATE_EXPIRING.copy(
            id = "production-candidate-statsread",
            creatureValuation = PRODUCTION_CANDIDATE_EXPIRING.creatureValuation.copy(statsReadTheBoard = true),
        )

        /**
         * [payoffsReadTheirFuel] on top of [PRODUCTION_CANDIDATE_EXPIRING] — the last pinned
         * candidate [LIVE] builds on — so `just arena production-candidate-expiring
         * production-candidate-synergy` measures this flag and nothing else. [LIVE] ships it.
         */
        val PRODUCTION_CANDIDATE_SYNERGY = PRODUCTION_CANDIDATE_EXPIRING.copy(
            id = "production-candidate-synergy",
            payoffsReadTheirFuel = true,
        )

        /**
         * [drawWithIdleMana] alone on top of [PRODUCTION], so a puzzle or an arena point that moves
         * is attributable to it.
         */
        val PRODUCTION_IDLEDRAW = PRODUCTION.copy(
            id = "production-idledraw",
            drawWithIdleMana = true,
        )

        /**
         * [drawWithIdleMana] on top of [PRODUCTION_CANDIDATE_EXPIRING] — the last pinned candidate
         * [LIVE] builds on — so `just arena production-candidate-expiring
         * production-candidate-idledraw` measures this flag and nothing else. [LIVE] ships it.
         */
        val PRODUCTION_CANDIDATE_IDLEDRAW = PRODUCTION_CANDIDATE_EXPIRING.copy(
            id = "production-candidate-idledraw",
            drawWithIdleMana = true,
        )

        /**
         * [fuelLoyaltyIsNotBoardValue] alone on top of [PRODUCTION], so a puzzle or an arena point
         * that moves is attributable to it.
         */
        /**
         * [landDropUnlocksSpells] on top of [PRODUCTION_CANDIDATE_EXPIRING] — the last pinned
         * candidate [LIVE] builds on — so `just arena production-candidate-expiring
         * production-candidate-landunlock` measures this flag and nothing else. [LIVE] ships it.
         */
        val PRODUCTION_CANDIDATE_LANDUNLOCK = PRODUCTION_CANDIDATE_EXPIRING.copy(
            id = "production-candidate-landunlock",
            landDropUnlocksSpells = true,
        )

        val PRODUCTION_FUELLOYALTY = PRODUCTION.copy(
            id = "production-fuelloyalty",
            fuelLoyaltyIsNotBoardValue = true,
        )

        /**
         * [fuelLoyaltyIsNotBoardValue] on top of [PRODUCTION_CANDIDATE_EXPIRING] — the last pinned
         * candidate [LIVE] builds on — so `just arena production-candidate-expiring
         * production-candidate-fuelloyalty` measures this flag and nothing else. [LIVE] ships it.
         */
        val PRODUCTION_CANDIDATE_FUELLOYALTY = PRODUCTION_CANDIDATE_EXPIRING.copy(
            id = "production-candidate-fuelloyalty",
            fuelLoyaltyIsNotBoardValue = true,
        )

        /**
         * [refuseDeadSearches] alone on top of [PRODUCTION], so a puzzle or an arena point that
         * moves is attributable to it.
         */
        val PRODUCTION_DEADSEARCH = PRODUCTION.copy(
            id = "production-deadsearch",
            refuseDeadSearches = true,
        )

        /**
         * [refuseDeadSearches] on top of [PRODUCTION_CANDIDATE_EXPIRING] — the profile the cited
         * game log was played on — so `just arena production-candidate-expiring
         * production-candidate-deadsearch 300` measures this flag and nothing else. [LIVE] ships it.
         */
        val PRODUCTION_CANDIDATE_DEADSEARCH = PRODUCTION_CANDIDATE_EXPIRING.copy(
            id = "production-candidate-deadsearch",
            refuseDeadSearches = true,
        )

        /**
         * [refuseEmptyPayoffs] alone on top of [PRODUCTION], so a puzzle or an arena point that
         * moves is attributable to it.
         */
        val PRODUCTION_EMPTYPAYOFF = PRODUCTION.copy(
            id = "production-emptypayoff",
            refuseEmptyPayoffs = true,
        )

        /**
         * [refuseEmptyPayoffs] on top of [PRODUCTION_CANDIDATE_EXPIRING] — the last pinned
         * candidate [LIVE] builds on — so `just arena production-candidate-expiring
         * production-candidate-emptypayoff` measures this flag and nothing else. [LIVE] ships it.
         */
        val PRODUCTION_CANDIDATE_EMPTYPAYOFF = PRODUCTION_CANDIDATE_EXPIRING.copy(
            id = "production-candidate-emptypayoff",
            refuseEmptyPayoffs = true,
        )

        /**
         * [fillUpToMaxTargets] alone on top of [PRODUCTION], so a puzzle or an arena point that
         * moves is attributable to it.
         */
        val PRODUCTION_UPTO = PRODUCTION.copy(
            id = "production-upto",
            fillUpToMaxTargets = true,
        )

        /**
         * [fillUpToMaxTargets] on top of [PRODUCTION_CANDIDATE_EXPIRING] — the last pinned
         * candidate [LIVE] builds on, so `just arena production-candidate-expiring
         * production-candidate-upto 300` measures this flag and nothing else. [LIVE] ships it.
         */
        val PRODUCTION_CANDIDATE_UPTO = PRODUCTION_CANDIDATE_EXPIRING.copy(
            id = "production-candidate-upto",
            fillUpToMaxTargets = true,
        )

        /**
         * [chumpForTheClock] alone on top of [PRODUCTION], so a puzzle or an arena point that
         * moves is attributable to it.
         */
        val PRODUCTION_CLOCKCHUMP = PRODUCTION.copy(
            id = "production-clockchump",
            chumpForTheClock = true,
        )

        /**
         * [holdUnusablePumps] alone on top of [PRODUCTION], so a puzzle or an arena point that
         * moves is attributable to it.
         */
        val PRODUCTION_UNUSABLEPUMPS = PRODUCTION.copy(
            id = "production-unusablepumps",
            holdUnusablePumps = true,
        )

        /**
         * [PRODUCTION_CANDIDATE_EXPIRING] — the profile the cited game logs were taken with — plus
         * [holdUnusablePumps].
         */
        val PRODUCTION_CANDIDATE_UNUSABLEPUMPS = PRODUCTION_CANDIDATE_EXPIRING.copy(
            id = "production-candidate-unusablepumps",
            holdUnusablePumps = true,
        )

        /**
         * [pumpsNeedAPlannedAttack] on top of [PRODUCTION_UNUSABLEPUMPS] — it only acts under
         * [holdUnusablePumps] — so `just arena production-unusablepumps production-plannedpumps
         * 300` prices it alone.
         */
        val PRODUCTION_PLANNEDPUMPS = PRODUCTION_UNUSABLEPUMPS.copy(
            id = "production-plannedpumps",
            pumpsNeedAPlannedAttack = true,
        )

        /**
         * [PRODUCTION_CANDIDATE_UNUSABLEPUMPS] plus [pumpsNeedAPlannedAttack], so `just arena
         * production-candidate-unusablepumps production-candidate-plannedpumps 300` measures this
         * flag and nothing else. [LIVE] ships it.
         */
        val PRODUCTION_CANDIDATE_PLANNEDPUMPS = PRODUCTION_CANDIDATE_UNUSABLEPUMPS.copy(
            id = "production-candidate-plannedpumps",
            pumpsNeedAPlannedAttack = true,
        )

        /**
         * [selectionCountsByValue] alone on top of [PRODUCTION], so a puzzle or an arena point that
         * moves is attributable to it.
         */
        val PRODUCTION_SELECTCOUNT = PRODUCTION.copy(
            id = "production-selectcount",
            selectionCountsByValue = true,
        )

        /**
         * [PRODUCTION_CANDIDATE_EXPIRING] — the profile the cited game logs were taken with — plus
         * [selectionCountsByValue].
         */
        val PRODUCTION_CANDIDATE_SELECTCOUNT = PRODUCTION_CANDIDATE_EXPIRING.copy(
            id = "production-candidate-selectcount",
            selectionCountsByValue = true,
        )

        /**
         * [informedChoiceDecisions] alone on top of [PRODUCTION], so a puzzle or an arena point
         * that moves is attributable to it.
         */
        val PRODUCTION_CHOICES = PRODUCTION.copy(
            id = "production-choices",
            informedChoiceDecisions = true,
        )

        /**
         * The promotion candidate: [PRODUCTION_CANDIDATE_EXPIRING] plus [informedChoiceDecisions].
         * Stacked on the expiring candidate because that is the live profile the 2026-10-09 log
         * review played; the combining PR decides what it finally stacks on.
         */
        val PRODUCTION_CANDIDATE_CHOICES = PRODUCTION_CANDIDATE_EXPIRING.copy(
            id = "production-candidate-choices",
            informedChoiceDecisions = true,
        )

        /**
         * [targetPolarityFromEffect] alone on top of [PRODUCTION], so a puzzle or arena point that
         * moves is attributable to it.
         */
        val PRODUCTION_POLARITY = PRODUCTION.copy(
            id = "production-polarity",
            targetPolarityFromEffect = true,
        )

        /**
         * The promotion candidate: [PRODUCTION_CANDIDATE_EXPIRING] — the
         * candidate [LIVE] starts from — plus
         * [targetPolarityFromEffect].
         */
        val PRODUCTION_CANDIDATE_POLARITY = PRODUCTION_CANDIDATE_EXPIRING.copy(
            id = "production-candidate-polarity",
            targetPolarityFromEffect = true,
        )

        /**
         * Everything Phase 4 added, on top of [LEGACY_V0]: the meaningful-action filter and the
         * four-tier decision budget at its nominal sizes. The arena agent `v0-phase4`.
         */
        val PHASE4 = AiProfile(
            id = "v0-phase4",
            useMeaningfulFilter = true,
            budgetPolicy = TieredBudgetPolicy(),
        )

        /**
         * Phase 6's card knowledge alone, on top of [LEGACY_V0]. The arena agent `v0-intent`:
         * `just arena v0 v0-intent 1000` is the phase's merge gate, and isolating it from Phase 4
         * is what makes that number attributable.
         */
        val PHASE6 = AiProfile(
            id = "v0-intent",
            useCardIntent = true,
        )

        /** Everything Phases 4 and 6 add — what the plan proposes to ship. */
        val PHASE4_PHASE6 = AiProfile(
            id = "v0-phase4-intent",
            useMeaningfulFilter = true,
            budgetPolicy = TieredBudgetPolicy(),
            useCardIntent = true,
        )

        /**
         * Phase 7's rollout evaluator alone, on top of [LEGACY_V0]. The arena agent `v0-rollout`:
         * `just arena v0 v0-rollout 1000` is the phase's merge gate, and isolating it from Phases 4
         * and 6 is what makes that number attributable to the rollouts.
         */
        val PHASE7 = AiProfile(
            id = "v0-rollout",
            rollouts = RolloutSettings.DEFAULT,
        )

        /** Phase 7 search over a fair, sampled hidden-information state. */
        val PHASE8 = AiProfile(
            id = "v0-rollout-determinized",
            rollouts = RolloutSettings.DEFAULT,
            determinizeHiddenInformation = true,
        )

        /** Everything Phases 4, 6 and 7 add — what the plan proposes to ship. */
        val PHASE4_PHASE6_PHASE7 = AiProfile(
            id = "v0-phase4-intent-rollout",
            useMeaningfulFilter = true,
            budgetPolicy = TieredBudgetPolicy(),
            useCardIntent = true,
            rollouts = RolloutSettings.DEFAULT,
        )

        val ECL_APPRENTICE = PRODUCTION.copy(
            id = "ecl-apprentice",
            evalWeightsId = "ecl-apprentice",
            restrictedToSet = "ECL",
        )

        val ECL_OVERLAY = PRODUCTION.copy(
            id = "ecl-overlay",
            evalWeightsId = "ecl-overlay",
            restrictedToSet = "ECL",
        )
    }
}

/** The only automatic promotion seam: a set-scoped profile cannot leak into another format. */
object AiProfileSelector {
    fun select(
        setCode: String?,
        requested: AiProfile?,
        fallback: AiProfile = AiProfile.PRODUCTION_CANDIDATE_COUNTERPATIENCE,
    ): AiProfile {
        if (requested == null) return fallback
        val restriction = requested.restrictedToSet ?: return requested
        return if (setCode?.uppercase() == restriction.uppercase()) requested else fallback
    }
}
